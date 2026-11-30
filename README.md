# Acebook

The application uses:
  - `gradle` to build the project
  - `thymeleaf` for templating
  - `flyway` to manage `postgres` db migrations
  - `playwright` for feature testing
  - `datafaker` to generate fake names for testing
  - `junit5` for unit testing
  - `zitadel` and `spring-security` for authentication and user management
  - `lombok` to generate getters and setters for us
  
Below, you'll find specific learning objectives for each tool.

## QuickStart Instructions

- Click "Use this template" to create a copy of this repo on your GitHub account.
- Open the codebase in an IDE like InteliJ or VSCode
  - If using IntelliJ, accept the prompt to install the Lombok plugin (if you don't get prompted, press command and comma
  to open the Settings and go to Plugins and search for Lombok made by Jetbrains and install).
- Create two new Postgres databases called `acebook_springboot_development` and `acebook_springboot_test`
- The project includes the Gradle wrapper (`./gradlew`), which downloads the right version of Gradle for you
- [Set up a Zitadel app](https://journey.makers.tech/pages/zitadel), then put your Zitadel instance's address (`issuer-uri`) and
  your app's `client-id` into `src/main/resources/application.yml`
- Build the app and start the server, using the Gradle command `./gradlew bootRun`
> The database migrations will run automatically at this point
- Visit `http://localhost:8080/` to sign up

## Running the tests

- Make sure the `acebook_springboot_test` database exists
- Run the tests with `./gradlew test`. The tests start the app themselves, so you don't need it running

Playwright downloads the browser it needs the first time you run the tests, which can take a minute or two.

> All the tests should pass. If one or more fail, read "Common Setup Issues" below.

## Writing tests with a signed-in user

When you use the app for real, you sign in through Zitadel. Doing that in a test would be slow and would need the
internet, so the tests skip it. Instead, every request in a test comes from a test user (`test-user@example.com`) who is
already signed in. This is set up in `config/TestSecurityConfiguration.java` in the test folder.

The app expects every signed-in person to have a row in the `users` table. `feature/PostTest.java` shows how to set
this up: before each test it saves a `User` for the test user, and after each test it empties the database. Your tests can then use the site
through Playwright and check the database afterwards.

If your test needs the test user's email address, use `TestSecurityConfiguration.TEST_USER_EMAIL` rather than typing it
out. You can also save extra users and posts through the repositories to test what happens with more than one user.

`config/AnonymousAccessTest.java` is different: it uses the app's real security setup to check that someone who isn't
signed in gets sent to Zitadel.

## Common Setup Issues

### Postgres connection refused

Both databases need to exist and be reachable at `localhost:5432`. The migrations run when the app starts, so the
databases must be there first.

### Playwright can't download a browser

The first test run downloads a browser. If your network blocks the download, see the
[Playwright docs](https://playwright.dev/java/docs/browsers) for how to install it yourself.

## Existing features

This app already has a few basic features
* A user can sign up using Zitadel
* A signed up user can sign in
* A signed in user can create posts at `/posts`
* A signed in user can sign out at `/logout`

### What is Zitadel?
Zitadel is a service that handles user authentication and authorisation for you, it will store data related to that such
as username, passwords, 2 factor codes, oauth details (e.g. log in with google) etc, but you still need to store all the information you want to
about the user e.g. favourite ice cream flavour, pet name etc. It’s not a database of users, it’s an auth handling service.

Using a third-party service means you don’t have to worry about protecting critical information like login data and gives
you automatic features like oauth integration for free. This can save businesses a lot of time and money.

## Design

This app uses the repository pattern. The repository pattern separates the business logic of models from the responsibility of connecting to the database and making queries. Take a look in the `src/main/java/repository` and you'll find `PostRepository` which generates and executes queries to Create, Read, Update and Delete (CRUD) posts. Depending on what you've built in the past, it might or might not feel familiar to you.

## Initial learning goals

You don't need an in-depth knowledge of each dependency listed above. Once you can tick off these learning goals,
you're ready to dive in.  It's assumed that you can already TDD the Takeaway Challenge, or something of similar
complexity, in Java. It's OK if you need to pause here with Acebook and learn how to do that now :)

### Gradle
- [ ] I can explain what build.gradle is for
- [ ] I can start the app using Gradle

### Thymeleaf
- [ ] I can explain the code in `posts/index.html`
- [ ] I can plan a new template that could be used for editing a post

### Flyway
- [ ] I can explain what a migration is
- [ ] I can explain when migrations are run
- [ ] I can explain the code in the two migration files in this directory `/db/migration/`
- [ ] I can explain the naming convention for flyway migration files

### Playwright
- [ ] I can explain the code in `feature.PostTest.java`
- [ ] I can write a new feature test that checks a user can see posts made by other users

### Faker
- [ ] I can explain what Faker does
- [ ] I can explain why it's useful

### JUnit5
- [ ] I can explain the code in `PostTest.java`
- [ ] I could add more test cases to `PostTest.java`

### The repository pattern
- [ ] I can explain the repository pattern

### SpringBoot
- [ ] I can diagram how this SpringBoot application handles `GET "/posts"`

### Spring Security and Zitadel
- [ ] I can explain how this app is secured
- [ ] I can explain how the tests sign a user in without using Zitadel

