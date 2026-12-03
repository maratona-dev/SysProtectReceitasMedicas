package com.sysprotect.receitasmedicas.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Collection;
import java.util.HexFormat;
import java.util.List;
import java.util.OptionalLong;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.config.JwtProperties;
import com.sysprotect.receitasmedicas.dto.request.LoginRequestDto;
import com.sysprotect.receitasmedicas.dto.request.MfaVerificationRequestDto;
import com.sysprotect.receitasmedicas.dto.request.RefreshTokenRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AuthResponseDto;
import com.sysprotect.receitasmedicas.enums.AuthStage;
import com.sysprotect.receitasmedicas.enums.MfaChallengeType;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.MfaChallenge;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.repository.MfaChallengeRepository;
import com.sysprotect.receitasmedicas.security.JwtTokenProvider;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private static final String TOKEN_TYPE_BEARER = "Bearer";
    private static final String DEFAULT_ROLE = "ROLE_USER";
    private static final int MAX_MFA_ATTEMPTS = 5;
    private static final Duration MFA_CHALLENGE_TTL = Duration.ofMinutes(5);

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final AppUserRepository appUserRepository;
    private final MfaChallengeRepository mfaChallengeRepository;
    private final TotpMfaService totpMfaService;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            JwtTokenProvider jwtTokenProvider,
            JwtProperties jwtProperties,
            AppUserRepository appUserRepository,
            MfaChallengeRepository mfaChallengeRepository,
            TotpMfaService totpMfaService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtTokenProvider = jwtTokenProvider;
        this.jwtProperties = jwtProperties;
        this.appUserRepository = appUserRepository;
        this.mfaChallengeRepository = mfaChallengeRepository;
        this.totpMfaService = totpMfaService;
    }

    @Override
    @Transactional
    public AuthResponseDto login(LoginRequestDto request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        AppUser user = appUserRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException(authentication.getName()));
        if (!user.isEnabled()) {
            throw new DisabledException("Usuário desabilitado.");
        }

        Instant now = Instant.now();
        mfaChallengeRepository.deleteAllForUser(user.getId());
        mfaChallengeRepository.deleteExpired(now);

        if (!user.isMfaEnabled()) {
            String secret = totpMfaService.generateSecret();
            user.setTotpSecretEncrypted(totpMfaService.encryptSecret(secret));
            appUserRepository.save(user);
            String challengeToken = createChallenge(user, MfaChallengeType.ENROLLMENT, now);
            return new AuthResponseDto(
                    AuthStage.MFA_SETUP_REQUIRED,
                    challengeToken,
                    secret,
                    totpMfaService.createProvisioningUri(secret, user.getUsername()),
                    null,
                    null,
                    null,
                    null);
        }

        String challengeToken = createChallenge(user, MfaChallengeType.LOGIN, now);
        return new AuthResponseDto(
                AuthStage.MFA_REQUIRED,
                challengeToken,
                null,
                null,
                null,
                null,
                null,
                null);
    }

    @Override
    @Transactional(noRollbackFor = BadCredentialsException.class)
    public AuthResponseDto verifyMfa(MfaVerificationRequestDto request) {
        String tokenHash = hashChallengeToken(request.challengeToken());
        MfaChallenge challenge = mfaChallengeRepository
                .findValidForUpdate(tokenHash, Instant.now(), MAX_MFA_ATTEMPTS)
                .orElseThrow(() -> new BadCredentialsException("Código inválido ou desafio expirado."));

        AppUser user = challenge.getUser();
        if (!user.isEnabled()) {
            throw new DisabledException("Usuário desabilitado.");
        }
        if (user.getTotpSecretEncrypted() == null) {
            throw new BadCredentialsException("Código inválido ou desafio expirado.");
        }

        String secret = totpMfaService.decryptSecret(user.getTotpSecretEncrypted());
        OptionalLong acceptedTimeStep = totpMfaService.verifyCode(
                secret,
                request.code(),
                user.getMfaLastAcceptedTimeStep());
        if (acceptedTimeStep.isEmpty()) {
            challenge.incrementFailedAttempts();
            if (challenge.getFailedAttempts() >= MAX_MFA_ATTEMPTS) {
                mfaChallengeRepository.delete(challenge);
            } else {
                mfaChallengeRepository.save(challenge);
            }
            throw new BadCredentialsException("Código inválido ou desafio expirado.");
        }

        if (challenge.getType() == MfaChallengeType.ENROLLMENT) {
            if (user.isMfaEnabled()) {
                throw new BadCredentialsException("Código inválido ou desafio expirado.");
            }
            user.setMfaEnabled(true);
        } else if (!user.isMfaEnabled()) {
            throw new BadCredentialsException("Código inválido ou desafio expirado.");
        }

        user.setMfaLastAcceptedTimeStep(acceptedTimeStep.getAsLong());
        appUserRepository.save(user);
        mfaChallengeRepository.delete(challenge);
        return emitirTokens(user.getUsername(), authoritiesFor(user));
    }

    @Override
    public AuthResponseDto refreshToken(RefreshTokenRequestDto request) {
        if (!jwtTokenProvider.validateRefreshToken(request.refreshToken())) {
            throw new BadCredentialsException("Refresh token inválido ou expirado.");
        }

        String username = jwtTokenProvider.getUsername(request.refreshToken());
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        if (!userDetails.isEnabled()) {
            throw new DisabledException("Usuário desabilitado.");
        }
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));
        if (!user.isMfaEnabled()) {
            throw new BadCredentialsException("É necessário configurar a autenticação em dois fatores.");
        }

        return emitirTokens(userDetails.getUsername(), userDetails.getAuthorities());
    }

    private String createChallenge(AppUser user, MfaChallengeType type, Instant now) {
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        mfaChallengeRepository.save(new MfaChallenge(
                user,
                hashChallengeToken(token),
                type,
                now.plus(MFA_CHALLENGE_TTL)));
        return token;
    }

    private String hashChallengeToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }

    private Collection<? extends GrantedAuthority> authoritiesFor(AppUser user) {
        List<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .filter(role -> role.isEnabled())
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .toList();
        return authorities;
    }

    private AuthResponseDto emitirTokens(
            String username,
            Collection<? extends GrantedAuthority> authorities) {
        String role = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .sorted()
                .findFirst()
                .orElse(DEFAULT_ROLE);

        String accessToken = jwtTokenProvider.createToken(username, role);
        String refreshToken = jwtTokenProvider.createRefreshToken(username);
        long expiresInSeconds = Duration.ofMillis(jwtProperties.getExpirationMs()).toSeconds();

        return new AuthResponseDto(
                AuthStage.AUTHENTICATED,
                null,
                null,
                null,
                accessToken,
                refreshToken,
                TOKEN_TYPE_BEARER,
                expiresInSeconds
        );
    }
}
