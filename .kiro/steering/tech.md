# Tech

- Backend: Java 17, dependency-free (JDK HttpServer) so the demo runs anywhere
  with only a JDK. Domain logic (diagnosis engine) is plain Java with no framework
  coupling, ready to port to Spring Boot.
- Frontend: vanilla HTML/CSS/JS, no build step. The demo must run standalone from
  a static file host; when the Java backend is present it uses the same diagnosis
  rules through the API.
- Tests: plain-Java assertion tests for the diagnosis engine, runnable with javac.
- No secrets in the repo. No external API keys required for the demo.
