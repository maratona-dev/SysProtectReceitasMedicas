package com.sysprotect.receitasmedicas.service;

import com.sysprotect.receitasmedicas.dto.request.LoginRequestDto;
import com.sysprotect.receitasmedicas.dto.response.LoginResponseDto;

public interface AuthService {

    LoginResponseDto login(LoginRequestDto request);

}
