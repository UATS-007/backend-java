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
| Java 17 appears or the compiler rejects release 21 | Compare the wrapper's Java version with the IDE project SDK. Set JAVA_HOME to the JDK root and put its bin directory first on PATH. |
| `javac` is missing | Install the complete JDK and reopen the terminal. |
| `Permission denied: ./mvnw` | On Linux or macOS, restore the executable bit with `chmod +x mvnw`. |
| Port 8080 is busy | Set `$env:PORT = '8081'` in PowerShell or `export PORT=8081` in a Unix shell and start the API from that same shell. For an IDE launch, set `PORT=8081` in the run configuration instead. Restart the API and check [the alternate health URL](http://localhost:8081/health). |
| Spotless fails during verification | Run [spotless:apply](../README.md#testing-and-formatting), review the changes and repeat the build. |
