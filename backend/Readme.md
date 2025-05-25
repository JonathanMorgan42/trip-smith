# Backend Template for SE PR Group Phase

## How to run it

### Start the backed
`mvn spring-boot:run`

### Start the backed with test data
If the database is not clean, the test data won't be inserted

`mvn spring-boot:run -Dspring-boot.run.profiles=generateData`

### Configure OAuth for local development

To use OAuth locally, create a `application-local.yml` in the same location as the normal `application.yml`
Then paste this into it, to overwrite the normal `application.yml` :
````
app:
  oauth2:
    frontend-redirect-url: "http://localhost:4200/#/login/oauth2/success"
````

Finally in IntelliJ go to `Edit Configurations` and add to your `BackendApplication` configuration the `local` profile. It should look like this then.
![img.png](readme_picture_1.png)

### Configure checkstyle.xml

Go to setting -> Code Style -> Import Scheme -> Checkstyle configuration -> checkstyle.xml