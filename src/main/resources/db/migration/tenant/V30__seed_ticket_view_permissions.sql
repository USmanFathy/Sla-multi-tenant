INSERT INTO permissions (id, name, description)

SELECT UUID_TO_BIN(UUID()), seed.name, seed.description

FROM (
         SELECT 'tickets.view' AS name,
                'View all tickets' AS description

         UNION ALL

         SELECT 'tickets.view.scoped',
                'View tickets within user scope'

     ) AS seed

         LEFT JOIN permissions p
                   ON p.name = seed.name

WHERE p.id IS NULL;


INSERT INTO role_permissions (role_id, permission_id)

SELECT r.id, p.id

FROM roles r

         CROSS JOIN permissions p

         LEFT JOIN role_permissions rp
                   ON rp.role_id = r.id
                       AND rp.permission_id = p.id

WHERE r.name = 'OWNER'

  AND p.name IN (
                 'tickets.view',
                 'tickets.view.scoped'
    )

  AND rp.role_id IS NULL;