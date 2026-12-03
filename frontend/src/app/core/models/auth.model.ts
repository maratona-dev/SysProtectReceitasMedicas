export interface LoginRequest {
  username: string;
  password: string;
}

export type AuthStage = 'MFA_SETUP_REQUIRED' | 'MFA_REQUIRED' | 'AUTHENTICATED';

export interface LoginResponse {
  stage: AuthStage;
  challengeToken?: string;
  totpSecret?: string;
  otpauthUri?: string;
  accessToken?: string;
  refreshToken?: string;
  tokenType?: string;
  expiresIn?: number;
  username?: string;
  role?: string;
}

export interface MfaVerificationRequest {
  challengeToken: string;
  code: string;
}
