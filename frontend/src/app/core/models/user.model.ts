export type UserRole = 'ADMIN' | 'USER';

export class User {
  id: string;
  username: string;
  name: string;
  roles: UserRole[];
  email?: string | null;

  constructor(data: {
    id: string;
    username: string;
    name: string;
    roles: UserRole[];
    email?: string | null;
  }) {
    this.id = data.id;
    this.username = data.username;
    this.name = data.name;
    this.roles = data.roles;
    this.email = data.email ?? null;
  }

  /** Primeira role (útil para templates existentes que ainda usam `role`). */
  get role(): UserRole | undefined {
    return this.roles?.[0];
  }
}
