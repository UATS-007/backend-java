# Flyway migrations and Neon branches

The Java backend manages the PostgreSQL schema shared by Java and Node.js.
With Flyway enabled, starting Spring Boot applies pending migrations to the
database selected by `DB_URL`. **Check the host before you start the API.**

| Task | Database to use |
| --- | --- |
| Run the API with the team's current schema | Neon `development` |
| Try an unmerged migration or a destructive query | Temporary branch of `development` |
| Run automated tests | Isolated PostgreSQL via [TEST_DB variables](local-development.md#database-tests) |
| Deploy a release | Neon `production` via the deployed backend |

## Write a migration

1. Update your Git branch from `development`. Check open PRs and agree on
   the next version with anyone changing the schema.
2. Add a SQL file under `src/main/resources/db/migration/`. Use a unique
   version and two underscores, for example `V2__add_google_sub.sql` if V1
   is the latest version. Recheck the number before merging.
3. Keep schema changes in Flyway. Set Hibernate to `ddl-auto=validate` when
   using JPA and disable automatic schema updates in other services.
   Manual changes in the SQL Editor cannot be replayed by CI or on production.
4. Check existing rows and both services before adding constraints or removing
   columns. For example, adding a required column to a populated table may
   require a nullable column, a data backfill and then a separate constraint.

**Once a migration runs on a shared database, keep its filename and contents
unchanged.** Flyway checks the recorded checksum on startup. Correct mistakes
with a new version. If validation fails, compare the migration with the
committed file before making further changes. Never clear the shared history
table to bypass validation.

## Test on a temporary Neon branch

Use this workflow for unmerged migrations, data backfills, column type changes
and destructive SQL. A branch starts with a snapshot of its parent. Later
writes stay on the branch where they were made.

1. In **YearByYear → Branches → Create branch**, choose `development` as the
   parent and **Branch data and schema**. Use a name such as
   `be1-42-planner-refactor` and set a short expiry if available.
2. Select the new branch in **Connect → Java**. Use the direct connection
   for `year_by_year`. Set `DB_URL`, `DB_USER` and `DB_PASSWORD` in a local
   run configuration following [PostgreSQL setup](local-development.md#postgresql-setup).
   Check for IDE or shell overrides. The database name alone cannot identify
   the branch. Match the effective JDBC host to the temporary endpoint.
3. Start the Java backend with Flyway enabled. In Neon SQL Editor, select
   the same temporary branch and inspect the migration history.

   ```sql
   SELECT version, description, success
   FROM public.flyway_schema_history
   ORDER BY installed_rank;
   ```

4. Check the expected schema and existing data. Restart the backend and
   verify the new version appears only once with `success = true`. If you
   revise unpublished SQL, test again on a fresh branch of `development`.
5. Stop the backend. Remove temporary overrides and switch back to code
   without pending experimental migrations before reconnecting to the shared
   database. Delete only your temporary branch when you finish testing.

## Roll out the change

- In the PR, include the migration version, test results and any required
  deployment order for Java and Node.js. CI checks a fresh PostgreSQL database.
- After merge, coordinate the first startup of the merged Java backend
  against `development`. Check the history query above before teammates rely
  on the new schema.
- When the release deploys, Flyway applies the same committed SQL against
  `production` using that database's own history. Verify the deployment logs.
  Test records stay on their original branch.

**Avoid Reset from parent on shared branches.** Resetting `development`
replaces its schema and data with the parent's state and can expose production
records to developers. Coordinate recovery with the database owner.
