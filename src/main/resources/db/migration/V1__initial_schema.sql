CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE user_roles (
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    role_id UUID REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE departments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    code VARCHAR(50) UNIQUE NOT NULL,
    parent_id UUID REFERENCES departments(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE positions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    code VARCHAR(50) UNIQUE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE employees (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID REFERENCES users(id),
    full_name VARCHAR(255) NOT NULL,
    iin VARCHAR(12) UNIQUE,
    email VARCHAR(100),
    phone VARCHAR(20),
    birth_date DATE,
    employed_at DATE NOT NULL,
    terminated_at DATE,
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'ON_LEAVE', 'TERMINATED')),
    department_id UUID REFERENCES departments(id),
    position_id UUID REFERENCES positions(id),
    grade VARCHAR(50),
    employment_type VARCHAR(20) DEFAULT 'FULL' CHECK (employment_type IN ('FULL', 'PART')),
    salary_base DECIMAL(15,2),
    salary_currency VARCHAR(3) DEFAULT 'KZT',
    work_schedule VARCHAR(255),
    manager_id UUID REFERENCES employees(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE file_storage (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    filename VARCHAR(255) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    path VARCHAR(500) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    size_bytes BIGINT NOT NULL,
    checksum VARCHAR(64),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE templates (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL CHECK (type IN ('CERTIFICATE', 'CONTRACT', 'NDA', 'ORDER', 'RESIGNATION')),
    engine VARCHAR(20) DEFAULT 'HTML' CHECK (engine IN ('HTML', 'DOCX')),
    body TEXT NOT NULL,
    placeholders JSONB,
    version INTEGER DEFAULT 1,
    is_active BOOLEAN DEFAULT true,
    created_by UUID REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE contracts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID REFERENCES employees(id) NOT NULL,
    number VARCHAR(50) UNIQUE,
    signed_at DATE,
    effective_from DATE NOT NULL,
    effective_to DATE,
    salary DECIMAL(15,2),
    type VARCHAR(20) DEFAULT 'LABOR' CHECK (type IN ('LABOR', 'NDA')),
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ACTIVE', 'TERMINATED')),
    file_id UUID REFERENCES file_storage(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE orders (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    type VARCHAR(20) NOT NULL CHECK (type IN ('HIRE', 'TRANSFER', 'VACATION', 'TERMINATION')),
    employee_id UUID REFERENCES employees(id) NOT NULL,
    number VARCHAR(50) UNIQUE,
    date DATE NOT NULL,
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ON_APPROVAL', 'APPROVED', 'REJECTED')),
    payload JSONB,
    file_id UUID REFERENCES file_storage(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE resignation_requests (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID REFERENCES employees(id) NOT NULL,
    requested_date DATE NOT NULL,
    reason TEXT,
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ON_APPROVAL', 'APPROVED', 'REJECTED')),
    file_id UUID REFERENCES file_storage(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE documents (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    type VARCHAR(20) NOT NULL CHECK (type IN ('CERTIFICATE', 'CONTRACT', 'NDA', 'ORDER', 'RESIGNATION')),
    employee_id UUID REFERENCES employees(id) NOT NULL,
    template_version_id UUID REFERENCES templates(id),
    number VARCHAR(50) UNIQUE,
    date DATE,
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'GENERATED', 'SIGNED', 'CANCELLED')),
    file_id UUID REFERENCES file_storage(id),
    meta JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE approvals (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    document_id UUID REFERENCES documents(id) NOT NULL,
    step_index INTEGER NOT NULL,
    approver_id UUID REFERENCES users(id) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    comment TEXT,
    acted_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE number_sequences (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    doc_type VARCHAR(50) UNIQUE NOT NULL,
    pattern VARCHAR(100) NOT NULL,
    last_value INTEGER DEFAULT 0,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE audit_log (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    timestamp TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    user_id UUID REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    entity VARCHAR(50) NOT NULL,
    entity_id UUID NOT NULL,
    data_diff JSONB
);

CREATE INDEX idx_employees_department ON employees(department_id);
CREATE INDEX idx_employees_position ON employees(position_id);
CREATE INDEX idx_employees_manager ON employees(manager_id);
CREATE INDEX idx_employees_status ON employees(status);
CREATE INDEX idx_documents_employee ON documents(employee_id);
CREATE INDEX idx_documents_type ON documents(type);
CREATE INDEX idx_documents_status ON documents(status);
CREATE INDEX idx_documents_created_at ON documents(created_at);
CREATE INDEX idx_approvals_document ON approvals(document_id);
CREATE INDEX idx_approvals_approver ON approvals(approver_id);
CREATE INDEX idx_audit_log_entity ON audit_log(entity, entity_id);
CREATE INDEX idx_audit_log_timestamp ON audit_log(timestamp);

INSERT INTO roles (name, description) VALUES
('ADMIN', 'System Administrator'),
('HR', 'HR Manager'),
('MANAGER', 'Department Manager'),
('EMPLOYEE', 'Regular Employee');

INSERT INTO departments (name, code) VALUES
('IT Department', 'IT'),
('HR Department', 'HR'),
('Finance Department', 'FIN'),
('Management', 'MGT');

INSERT INTO positions (name, code) VALUES
('Software Developer', 'DEV'),
('HR Manager', 'HR_MGR'),
('Project Manager', 'PM'),
('Director', 'DIR'),
('Accountant', 'ACC');

INSERT INTO number_sequences (doc_type, pattern, last_value) VALUES
('CERTIFICATE', 'CERT-{yyyyMMdd}-{seq}', 0),
('CONTRACT', 'CTR-{yyyy}-{seq}', 0),
('ORDER', 'ORD-{yyyy}-{seq}', 0),
('NDA', 'NDA-{yyyy}-{seq}', 0),
('RESIGNATION', 'RSN-{yyyy}-{seq}', 0);

INSERT INTO users (username, email, password_hash, first_name, last_name) VALUES
('admin', 'admin@company.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFq5ldXPqOeQ5o.4kpIQHaa', 'Admin', 'User');

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ADMIN';
