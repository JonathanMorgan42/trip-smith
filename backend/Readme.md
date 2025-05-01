# Backend Template for SE PR Group Phase

## How to run it

### Start the backed
`mvn spring-boot:run`

### Start the backed with test data
If the database is not clean, the test data won't be inserted

`mvn spring-boot:run -Dspring-boot.run.profiles=generateData`

### Configure checkstyle.xml

Go to setting -> Code Style -> Import Scheme -> Checkstyle configuration -> checkstyle.xml