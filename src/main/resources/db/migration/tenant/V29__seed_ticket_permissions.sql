INSERT INTO permissions (id, name, description)

SELECT
    UUID_TO_BIN(UUID()),
    'tickets.create',
    'Create new tickets'

    WHERE NOT EXISTS (
    SELECT 1
    FROM permissions
    WHERE name = 'tickets.create'
);


INSERT INTO role_permissions (role_id, permission_id)

SELECT r.id, p.id
FROM roles r
         CROSS JOIN permissions p

         LEFT JOIN role_permissions rp
                   ON rp.role_id = r.id
                       AND rp.permission_id = p.id

WHERE r.name = 'OWNER'
  AND p.name = 'tickets.create'
  AND rp.role_id IS NULL;