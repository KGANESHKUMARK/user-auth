-- Core user profiles (aligned with Supabase auth.users.id)
CREATE TABLE profiles (
  id uuid PRIMARY KEY,
  email text UNIQUE NOT NULL,
  full_name text,
  mobile_number text UNIQUE,
  is_active boolean DEFAULT true,
  created_at timestamptz DEFAULT now(),
  updated_at timestamptz DEFAULT now(),
  last_login_at timestamptz
);

-- Multi-tenant projects
CREATE TABLE projects (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  name text UNIQUE NOT NULL,
  description text,
  created_at timestamptz DEFAULT now()
);

-- User-project associations
CREATE TABLE user_projects (
  user_id uuid NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
  project_id uuid NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
  signed_up_at timestamptz DEFAULT now(),
  PRIMARY KEY (user_id, project_id)
);

-- RBAC: Roles
CREATE TABLE roles (
  id serial PRIMARY KEY,
  name text UNIQUE NOT NULL,
  description text
);

-- Default roles
INSERT INTO roles (name, description)
VALUES
  ('APP_ADMIN', 'Full access to all application features'),
  ('APP_MANAGER', 'Manage projects and users'),
  ('APP_VIEWER', 'Read-only access to application data');

-- RBAC: Permissions
CREATE TABLE permissions (
  id serial PRIMARY KEY,
  resource text NOT NULL,
  action text NOT NULL,
  UNIQUE(resource, action)
);

-- Default permissions
INSERT INTO permissions (resource, action)
VALUES
  ('APP', 'READ'),
  ('APP', 'EDIT'),
  ('APP', 'DELETE'),
  ('APP', 'CREATE');

-- Role-permission mappings
CREATE TABLE role_permissions (
  role_id int REFERENCES roles(id) ON DELETE CASCADE,
  permission_id int REFERENCES permissions(id) ON DELETE CASCADE,
  PRIMARY KEY (role_id, permission_id)
);

-- Assign permissions to roles
-- Admin gets all permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT (SELECT id FROM roles WHERE name='APP_ADMIN'), id FROM permissions;

-- Manager gets READ + EDIT + CREATE
INSERT INTO role_permissions (role_id, permission_id)
VALUES
  ((SELECT id FROM roles WHERE name='APP_MANAGER'), (SELECT id FROM permissions WHERE resource='APP' AND action='READ')),
  ((SELECT id FROM roles WHERE name='APP_MANAGER'), (SELECT id FROM permissions WHERE resource='APP' AND action='EDIT')),
  ((SELECT id FROM roles WHERE name='APP_MANAGER'), (SELECT id FROM permissions WHERE resource='APP' AND action='CREATE'));

-- Viewer gets READ only
INSERT INTO role_permissions (role_id, permission_id)
VALUES
  ((SELECT id FROM roles WHERE name='APP_VIEWER'), (SELECT id FROM permissions WHERE resource='APP' AND action='READ'));

-- Multi-tenant user-role assignments
CREATE TABLE user_roles (
  user_id uuid NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
  role_id int NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
  project_id uuid NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
  assigned_at timestamptz DEFAULT now(),
  PRIMARY KEY (user_id, role_id, project_id)
);

-- Audit logging
CREATE TABLE audit_logs (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  actor_id uuid REFERENCES profiles(id) ON DELETE SET NULL,
  project_id uuid REFERENCES projects(id) ON DELETE SET NULL,
  action text NOT NULL,
  resource text,
  description text,
  created_at timestamptz DEFAULT now()
);

-- Indexes for performance
CREATE INDEX idx_profiles_email ON profiles(email);
CREATE INDEX idx_profiles_mobile ON profiles(mobile_number);
CREATE INDEX idx_profiles_last_login ON profiles(last_login_at);
CREATE INDEX idx_user_projects_user ON user_projects(user_id);
CREATE INDEX idx_user_projects_project ON user_projects(project_id);
CREATE INDEX idx_roles_name ON roles(name);
CREATE INDEX idx_permissions_resource_action ON permissions(resource, action);
CREATE INDEX idx_role_permissions_role ON role_permissions(role_id);
CREATE INDEX idx_role_permissions_permission ON role_permissions(permission_id);
CREATE INDEX idx_user_roles_user ON user_roles(user_id);
CREATE INDEX idx_user_roles_role ON user_roles(role_id);
CREATE INDEX idx_user_roles_project ON user_roles(project_id);
CREATE INDEX idx_audit_logs_actor_id ON audit_logs(actor_id);
CREATE INDEX idx_audit_logs_project_id ON audit_logs(project_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at);
CREATE INDEX idx_audit_logs_action ON audit_logs(action);
CREATE INDEX idx_audit_logs_actor_project ON audit_logs(actor_id, project_id);
