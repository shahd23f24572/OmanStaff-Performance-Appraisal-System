# OmanStaff Performance Appraisal System

Advanced Programming (COMP 20014.1), Middle East College, Summer 2026.

Shahd Ibrahim Jan Mohamed Al Balushi, 23F24572.

A client-server program that works out an employee appraisal.
 
The client asksfor an employee ID and sends it to the server over a socket. 

The server reads that employee and their four marks from a Java DB database, applies the weightings, and sends the result back for the client to print.

## Folders

```
src/omanstaff/
    client/     the console client
    server/     the server, its threads, and the scoring rules
    db/         the JDBC connection
    model/      Employee, PerformanceScore, AppraisalResult
    utility/    the ArrayList menu program
sql/            scripts to create the tables and load the test records
```




## Running it

Needs JDK 17, and the Derby network server listening on port 1527. 

Run the SQL scripts in `sql/` first so the tables exist.

```
dir /s /b src\*.java > sources.txt
javac -d build -cp derbyclient.jar @sources.txt

java -cp build;derbyclient.jar omanstaff.server.ServerMain
java -cp build;derbyclient.jar omanstaff.client.ClientMain
java -cp build omanstaff.utility.UtilityMenuMain
```

Start the server before the client, or the client has nothing to connect to.
