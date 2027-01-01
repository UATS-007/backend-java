# Local development

Use the [quick start](../README.md#quick-start) once Git and JDK 21 are
available in your terminal. The build and application work independently of
your choice of editor.

## Install Git and JDK 21

Pick the instructions for your OS. [Temurin 21](https://adoptium.net/temurin/releases/?version=21)
is one JDK option and matches the distribution in the [Dockerfile](../Dockerfile).
Choose the JDK package so that you also get the Java compiler.

### Windows

1. Install [Git for Windows](https://git-scm.com/downloads/win) with command-line access.
2. Run the [Temurin MSI installer](https://adoptium.net/installation/windows/).
   Enable the PATH and JAVA_HOME options if you want this JDK as your default.
3. Open a new PowerShell window. If another project needs a different default
   JDK, select Java 21 for just this session instead. Replace the example path
   with your installed JDK directory (the folder containing `bin`).

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-21'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

### Linux

Install [Git](https://git-scm.com/downloads/linux) and a JDK 21 package for
your distribution. For example, on Ubuntu with OpenJDK 21 available:

```sh
sudo apt update
sudo apt install git openjdk-21-jdk
```

For other distributions, see the [Temurin Linux packages](https://adoptium.net/installation/linux/).
To select an installed JDK for the current shell, substitute its actual path:

```sh
export JAVA_HOME=/path/to/jdk-21
export PATH="$JAVA_HOME/bin:$PATH"
```

### macOS

Install [Git](https://git-scm.com/downloads/mac) and the
[Temurin macOS package](https://adoptium.net/installation/macOS/).
Choose aarch64 for Apple silicon or x64 for Intel. To select JDK 21 in the
current shell, run:

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
```

## Verify the environment

Run `git --version`, `java -version` and `javac -version`. Both Java tools
should report 21. From the cloned repository root, check the wrapper too:

| Task | Windows PowerShell | Linux / macOS |
| --- | --- | --- |
| Show Maven and Java versions | `.\mvnw.cmd --version` | `./mvnw --version` |
| Download dependencies and plugins only | `.\mvnw.cmd dependency:go-offline` | `./mvnw dependency:go-offline` |

The download step is optional. The [wrapper configuration](../.mvn/wrapper/maven-wrapper.properties)
selects Maven. The first build downloads the artifacts it needs and caches
them under `~/.m2` by default. Run the [quick start](../README.md#quick-start)
to verify the build and start the server.

## PostgreSQL setup

The health-only backend can run without a database. Once the backend uses
PostgreSQL, request access to the **YearByYear** Neon project. The shared
`development` branch is for local development. Use `production` only for the
deployed service, with credentials set in its runtime environment.

If your Git branch contains an unmerged migration, follow the
[temporary Neon branch workflow](database-migrations.md#test-on-a-temporary-neon-branch)
before starting the API.

1. In Neon, select **development → Connect → Java**. Choose the direct
   connection (pooling off) and the `year_by_year` database.
2. If you don't already have a `.env`, copy [.env.example](../.env.example)
   to `.env` beside `pom.xml`. Run the application from that directory.
   Spring reads the file as Java properties. Shell or IDE environment
   variables override file values.
3. Set the three `DB_` variables for the application. Leave the `TEST_DB_`
   lines commented out until you set up a separate test database.

| Application | Tests | Value |
| --- | --- | --- |
| `DB_URL` | `TEST_DB_URL` | JDBC URL, with username and password removed. Retain the Neon TLS options for development. |
| `DB_USER` | `TEST_DB_USER` | PostgreSQL role for the selected database |
| `DB_PASSWORD` | `TEST_DB_PASSWORD` | Password for that role |

To verify access, connect a SQL client to the development endpoint with those
credentials and run `SELECT current_database(), current_user;`. Expect
`year_by_year` and your selected role. Check the host against the development
endpoint since the database name is shared across branches.

### Database tests

GitHub Actions supplies the three test variables for a disposable PostgreSQL
18 service. Local Spring tests that use a database require all three test
variables (no defaults). Point them at a dedicated test database, never at
the shared development or production endpoint. For example, with Docker:

```sh
docker run --rm -d --name year-by-year-test -p 127.0.0.1:55432:5432 -e POSTGRES_DB=year_by_year_test -e POSTGRES_USER=test_user -e POSTGRES_PASSWORD=test_password postgres:18
```

In your local `.env`, remove the leading `#` from each of the three `TEST_DB_`
lines. If those lines are missing, copy the test section from
[.env.example](../.env.example) first.

Check readiness with `docker exec year-by-year-test pg_isready -h localhost -U test_user -d year_by_year_test`.
Once it reports `accepting connections`, run [clean verify](../README.md#testing-and-formatting).
Run `docker stop year-by-year-test` to discard the test database.

## Configure an IDE (optional)

Choose one editor. Open the folder containing `pom.xml`. Use JDK 21 for
the project and build, even if the IDE itself runs on another Java version.

### IntelliJ IDEA

1. [Install IntelliJ IDEA](https://www.jetbrains.com/idea/download/) and open the project as a Maven project.
2. Under **Project Structure**, select JDK 21 as the project SDK.
3. In Maven settings select the Maven Wrapper and set the runner JRE to the project JDK.
4. Reload all projects from the Maven tool window.

### Visual Studio Code

1. [Install VS Code](https://code.visualstudio.com/download) and the [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack).
2. Open the project folder and wait for the Maven import to finish.
3. Run **Java: Configure Java Runtime** from the Command Palette and verify the project uses Java 21.

### Eclipse

1. [Install Eclipse IDE for Java Developers](https://www.eclipse.org/downloads/packages/).
2. In **Java > Installed JREs**, add the JDK 21 directory. Under **Installed JREs > Execution Environments**, select **JavaSE-21** and associate it with that JDK.
3. Select **File > Import > Maven > Existing Maven Projects** and choose the repository root.
4. Select the detected POM and finish the import.

In any IDE, run the main method of `com.uats007.backend.BackendJavaApplication`
and check the [health endpoint](../README.md#api). Use the wrapper commands
from the README for the same build checks across editors.

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| PostgreSQL rejects the JVM time zone (for example, `Europe/Kiev`) | Maven tests use UTC. For tests launched directly in IntelliJ, add `-Duser.timezone=UTC` to the JUnit run configuration's VM options. |
| Tests fail with `'url' must start with "jdbc"` | Check that `TEST_DB_URL` is uncommented and starts with `jdbc:postgresql://`. Tests use the [separate test database](#database-tests) even when `DB_URL` is set. |
| Java 17 appears or the compiler rejects release 21 | Compare the wrapper's Java version with the IDE project SDK. Set JAVA_HOME to the JDK root and put its bin directory first on PATH. |
| `javac` is missing | Install the complete JDK and reopen the terminal. |
| `Permission denied: ./mvnw` | On Linux or macOS, restore the executable bit with `chmod +x mvnw`. |
| Port 8080 is busy | Set `$env:PORT = '8081'` in PowerShell or `export PORT=8081` in a Unix shell and start the API from that same shell. For an IDE launch, set `PORT=8081` in the run configuration instead. Restart the API and check [the alternate health URL](http://localhost:8081/health). |
| Spotless fails during verification | Run [spotless:apply](../README.md#testing-and-formatting), review the changes and repeat the build. |
