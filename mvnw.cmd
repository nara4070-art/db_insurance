@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup batch script
@REM ----------------------------------------------------------------------------
@IF "%__MVNW_ARG0_NAME__%"=="" (SET __MVNW_ARG0_NAME__=%~nx0)
@SET PN=%__MVNW_ARG0_NAME__%
@SET WRAPPER_JAR="%~dp0.mvn\wrapper\maven-wrapper.jar"
@SET WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain
@SET DOWNLOAD_URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar"

@SET JAVA_HOME_CANDIDATE=
@FOR /F "usebackq tokens=2*" %%A IN (`REG QUERY HKLM\Software\JavaSoft\JDK /v CurrentVersion 2^>nul`) DO @SET JAVA_VERSION=%%B
@FOR /F "usebackq tokens=2*" %%A IN (`REG QUERY HKLM\Software\JavaSoft\JDK\%JAVA_VERSION% /v JavaHome 2^>nul`) DO @SET JAVA_HOME_CANDIDATE=%%B

@IF NOT "%JAVA_HOME_CANDIDATE%"=="" (
    @IF NOT EXIST "%JAVA_HOME_CANDIDATE%\bin\java.exe" SET JAVA_HOME_CANDIDATE=
)

@IF "%JAVA_HOME_CANDIDATE%"=="" (
    @IF NOT "%JAVA_HOME%"=="" SET JAVA_HOME_CANDIDATE=%JAVA_HOME%
)

@SET JAVA_EXE=java
@IF NOT "%JAVA_HOME_CANDIDATE%"=="" SET JAVA_EXE=%JAVA_HOME_CANDIDATE%\bin\java.exe

@"%JAVA_EXE%" -classpath %WRAPPER_JAR% "-Dmaven.multiModuleProjectDirectory=%~dp0" %WRAPPER_LAUNCHER% %MAVEN_CONFIG% %*
