INSERT INTO permissions (id, name, description)
VALUES
    (
        UUID_TO_BIN(UUID()),
        'registrations.view',
        'View user registration requests'
    ),
    (
        UUID_TO_BIN(UUID()),
        'registrations.approve',
        'Approve user registration requests'
    ),
    (
        UUID_TO_BIN(UUID()),
        'registrations.reject',
        'Reject user registration requests'
    );


INSERT INTO role_permissions (role_id, permission_id)

SELECT r.id, p.id

FROM roles r

         CROSS JOIN permissions p

WHERE r.name = 'OWNER'

  AND p.name IN (
                 'registrations.view',
                 'registrations.approve',
                 'registrations.reject'
    );