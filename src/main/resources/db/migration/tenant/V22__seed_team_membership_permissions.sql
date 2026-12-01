INSERT INTO permissions (id, name, description)

SELECT UUID_TO_BIN(UUID()), seed.name, seed.description

FROM (
         SELECT 'teams.members.view' AS name,
                'View team members' AS description

         UNION ALL
         SELECT 'teams.members.add', 'Add team members'

         UNION ALL
         SELECT 'teams.members.remove', 'Remove team members'

         UNION ALL
         SELECT 'teams.members.manage-leader', 'Manage team leader'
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
                 'teams.members.view',
                 'teams.members.add',
                 'teams.members.remove',
                 'teams.members.manage-leader'
    )

  AND rp.role_id IS NULL;