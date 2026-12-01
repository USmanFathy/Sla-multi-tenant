INSERT INTO permissions (id, name, description)

SELECT UUID_TO_BIN(UUID()), seed.name, seed.description

FROM (
         SELECT 'teams.members.add.scoped' AS name,
                'Add members to managed teams' AS description

         UNION ALL

         SELECT 'teams.members.remove.scoped',
                'Remove members from managed teams'

     ) AS seed

         LEFT JOIN permissions p
                   ON p.name = seed.name

WHERE p.id IS NULL;