INSERT INTO permissions (id, name, description)
SELECT UUID_TO_BIN(UUID()), seed.name, seed.description
FROM (
         SELECT 'teams.view' AS name,
                'View teams' AS description

         UNION ALL
         SELECT 'teams.create', 'Create teams'

         UNION ALL
         SELECT 'teams.update', 'Update teams'

         UNION ALL
         SELECT 'teams.delete', 'Delete teams'

         UNION ALL
         SELECT 'teams.manage-status', 'Manage team status'

         UNION ALL
         SELECT 'teams.change-department', 'Transfer teams'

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
                 'teams.view',
                 'teams.create',
                 'teams.update',
                 'teams.delete',
                 'teams.manage-status',
                 'teams.change-department'
    )

  AND rp.role_id IS NULL;