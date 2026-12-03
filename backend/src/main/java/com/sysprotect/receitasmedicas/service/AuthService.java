package com.sysprotect.receitasmedicas.service;

import com.sysprotect.receitasmedicas.dto.request.LoginRequestDto;
import com.sysprotect.receitasmedicas.dto.request.MfaVerificationRequestDto;
import com.sysprotect.receitasmedicas.dto.request.RefreshTokenRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AuthResponseDto;

public interface AuthService {

    AuthResponseDto login(LoginRequestDto request);

    AuthResponseDto verifyMfa(MfaVerificationRequestDto request);

    AuthResponseDto refreshToken(RefreshTokenRequestDto request);
}
