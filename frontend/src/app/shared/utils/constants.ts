export const APP_NAME = 'SysProtect';
export const APP_NAME_FULL = 'SysProtect - Receitas Médicas';

export const ROUTES = {
  LOGIN: 'login',
  DASHBOARD: 'dashboard',
  PACIENTES: 'pacientes',
  MEDICOS: 'medicos',
  MEDICAMENTOS: 'medicamentos',
  RECEITAS: 'receitas',
  ANALISES: 'analises',
  FRAUDES: 'fraudes',
  USUARIOS: 'usuarios',
  REGRAS: 'regras',
  AUDITORIA: 'auditoria',
  ACCESS_DENIED: 'access-denied',
  NOT_FOUND: 'not-found',
} as const;

export const STORAGE_KEYS = {
  TOKEN: 'sp_auth_token',
} as const;

export const ROLE_LABELS: Record<string, string> = {
  ADMIN: 'Administrador',
  USER: 'Usuário',
};

export const API_PATH = '/api';
