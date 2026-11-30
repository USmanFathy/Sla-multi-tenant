INSERT INTO permissions (id, name, description)

SELECT
    UUID_TO_BIN(UUID()),
    'departments.delete',
    'Delete departments'

    WHERE NOT EXISTS (
    SELECT 1
    FROM permissions
    WHERE name = 'departments.delete'
);


INSERT INTO role_permissions (
    role_id,
    permission_id
)

SELECT r.id, p.id

FROM roles r

         CROSS JOIN permissions p

WHERE r.name = 'OWNER'

  AND p.name = 'departments.delete'

  AND NOT EXISTS (
    SELECT 1
    FROM role_permissions rp
    WHERE rp.role_id = r.id
      AND rp.permission_id = p.id
);