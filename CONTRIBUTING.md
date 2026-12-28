# Maintaining development documentation

When a change affects local setup, update the instructions in the same pull
request. Use the table below to update the [README](README.md) and the
[local development guide](docs/local-development.md).

| Change | Where and how to update it |
| --- | --- |
| Java library or Maven plugin | Add it to `pom.xml` under `dependencies` or `build/plugins`. Use managed versions where available. Only list tools that developers must install themselves under README prerequisites. |
| Maven version | Update `distributionUrl` in `.mvn/wrapper/maven-wrapper.properties`. If upgrading the wrapper itself, regenerate and review both launcher scripts and the wrapper configuration. |
| JDK version | Align `java.version` in `pom.xml`, both Java images in `Dockerfile`, the README prerequisites and the JDK examples in the local development guide. |
| Required local tool | Add its name, version, purpose and official installation link to `README.md`. Add OS-specific steps and a verification command to the local development guide. |
| External service or database | Document how to connect and verify access in the local development guide. Specify whether developers need a local installation or access to a shared service. |
| Environment variable | Describe its name, purpose, required status and default (if any) in the local development guide. Keep examples consistent with `src/main/resources/application.properties`. Use placeholders for credentials and never commit secrets. |
| Startup command, port or health check | Update the quick start and API examples in `README.md`. Check related links and troubleshooting steps in the local development guide. |
| IDE setting or recurring setup problem | Update the relevant editor instructions or add a symptom and fix under Troubleshooting in the local development guide. |

## Before opening a pull request

- [ ] Check that the README lists every new prerequisite and links to its installation guide.
- [ ] Check the [Technologies table](README.md#technologies) against `pom.xml` and `.mvn/wrapper/maven-wrapper.properties`. For Swagger UI, check the resolved `org.webjars:swagger-ui` version in the Maven dependency tree.
- [ ] Follow the changed setup steps and verify the documented versions and defaults.
- [ ] Run `clean verify` using the [Maven Wrapper commands](README.md#testing-and-formatting).
- [ ] If startup changed, run the API and compare the health response with the README.
