# SE PR Group Phase

## First Steps

Navigate to the root folder of the project and execute `npm install`. Based on the _package.json_ file, npm will download all required node_modules to run an Angular application.
Afterwards, execute `npm install -g @angular/cli` to install the Angular CLI globally.

## Development

### Development environment variables

Copy `environment.ts` and name it `environment.local.ts`. This file will be ignored by git so you can add api keys and secrets without risk of exposing them to git.

### Development server

Use `npm run start:local` to start the app locally on port 4200. Needs the `environment.local.ts` file to exist.

### Code scaffolding

Run `ng generate component component-name` to generate a new component. You can also use `ng generate directive|pipe|service|class|guard|interface|enum|module`.

### Build

Run `ng build` to build the project. The build artifacts will be stored in the `dist/` directory. Use the `--prod` flag for a production build.

### Further help

To get more help on the Angular CLI use `ng help` or go check out the [Angular CLI README](https://github.com/angular/angular-cli/blob/master/README.md).
