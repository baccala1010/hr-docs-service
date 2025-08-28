DO $$
DECLARE
    admin_user_id UUID;
BEGIN
    SELECT id INTO admin_user_id FROM users WHERE username = 'admin';

    INSERT INTO templates (name, type, engine, body, version, is_active, created_by, placeholders) VALUES (
        'Справка с места работы (стандартная)',
        'CERTIFICATE',
        'HTML',
        '<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Справка с места работы</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 40px; line-height: 1.6; }
        .header { text-align: center; margin-bottom: 30px; }
        .content { margin: 20px 0; }
    </style>
</head>
<body>
    <div class="header">
        <h2>СПРАВКА</h2>
        <p>№ {{document.number}} от {{document.date}}</p>
    </div>
    <div class="content">
        <p>Настоящая справка выдана <strong>{{employee.fullName}}</strong>,
           работающему(ей) в {{company.name}} в должности {{employee.position}} с {{employee.hireDate}}.</p>
        <p>Отдел: {{employee.department}}</p>
        {{#if certificate.includeSalary}}
        <p>Оклад: {{employee.salaryBase}} {{employee.salaryCurrency}}</p>
        {{/if}}
        <p>Справка выдана по месту требования.</p>
        <p>Дата: {{now}}</p>
    </div>
</body>
</html>',
        1,
        true,
        admin_user_id,
        '{"certificate": {"includeSalary": "boolean"}}'::jsonb
    );

    -- Шаблон трудового договора
    INSERT INTO templates (name, type, engine, body, version, is_active, created_by, placeholders) VALUES (
        'Трудовой договор (стандартный)',
        'CONTRACT',
        'HTML',
        '<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Трудовой договор</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 40px; line-height: 1.6; }
        .header { text-align: center; margin-bottom: 30px; }
    </style>
</head>
<body>
    <div class="header">
        <h2>ТРУДОВОЙ ДОГОВОР</h2>
        <p>№ {{document.number}} от {{document.date}}</p>
    </div>
    <p><strong>Работодатель:</strong> {{company.name}}</p>
    <p><strong>Работник:</strong> {{employee.fullName}}</p>
    <p>Должность: {{employee.position}}</p>
    <p>Отдел: {{employee.department}}</p>
    <p>Оклад: {{employee.salaryBase}} {{employee.salaryCurrency}}</p>
</body>
</html>',
        1,
        true,
        admin_user_id,
        '{"contract": {"effectiveFrom": "date", "effectiveTo": "date"}}'::jsonb
    );

END $$;
