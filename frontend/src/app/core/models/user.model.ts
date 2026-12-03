export interface UserRole {
  id: string;
  name: string;
  enabled: boolean;
}

export interface UserUnit {
  id: string;
  codigo: string;
  nome: string;
  descricao: string;
  ativo: boolean;
}

export interface AuthUser {
  id: string;
  username: string;
  fullName: string;
  enabled: boolean;
  roles: UserRole[];
  unidadesGestoras: UserUnit[];
}

export interface JwtPayload {
  sub: string;
  role?: string;
  exp?: number;
  iat?: number;
}
