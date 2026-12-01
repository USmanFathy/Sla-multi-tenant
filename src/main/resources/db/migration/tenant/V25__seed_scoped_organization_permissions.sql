INSERT INTO permissions (
    id,
    name,
    description
)

SELECT
    UUID_TO_BIN(UUID()),
    'teams.members.view.scoped',
    'View members of managed teams and departments'

    WHERE NOT EXISTS (

    SELECT 1
    FROM permissions
    WHERE name = 'teams.members.view.scoped'

);