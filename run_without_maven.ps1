# Helper script to compile and run the InstrumentForm without Maven.
# - Downloads MySQL Connector/J 8.0.33 into ./lib if missing
# - Compiles Java sources under src/main/java into ./out
# - Runs the Swing application

$jar = "lib\mysql-connector-java-8.0.33.jar"
if (!(Test-Path $jar)) {
    Write-Host "Downloading MySQL Connector/J..."
    New-Item -ItemType Directory -Path lib -Force | Out-Null
    Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.33/mysql-connector-java-8.0.33.jar" -OutFile $jar
}

$out = "out"
if (!(Test-Path $out)) { New-Item -ItemType Directory -Path $out -Force | Out-Null }

# Gather .java source files
$files = Get-ChildItem -Path src\main\java -Filter *.java -Recurse | ForEach-Object { $_.FullName }
if ($files.Count -eq 0) {
    Write-Error "No Java source files found under src/main/java"
    exit 1
}

Write-Host "Compiling $($files.Count) java files..."
javac -cp $jar -d $out $files
if ($LASTEXITCODE -ne 0) { Write-Error "Compilation failed."; exit $LASTEXITCODE }

Write-Host "Compilation successful. Running the Swing application..."
java -cp "$out;$jar" com.projectwarehouse.ui.InstrumentForm
