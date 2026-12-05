# BriefReady

Paste a vague client request. BriefReady shows what is confirmed, unclear or missing, each with a quote from the client's own words. It also gives a draft brief, a checklist and questions to send back to the client. Nothing is stored. There is no login.

## How it works
- The AI (Gemini) only returns a status and a quote for each of 12 project decisions.
- The backend checks that every quote really appears in the pasted text, and marks anything it cannot find as Missing.
- The brief, checklist and questions are built by plain Java code from the checked items.

Status: work in progress.

## Stack
Java 21, Spring Boot 4, plain HTML/CSS/JavaScript, Google Gemini API.

## Run locally
Set `GEMINI_API_KEY` (and optionally `GEMINI_MODEL`), then:

    mvn spring-boot:run

Open http://localhost:8080

## Disclosure
- The backend was written with Claude as a coding assistant. I run, test and review it.
- The frontend (HTML, CSS, JavaScript) was written by Claude from my spec.
- The review itself uses Google's Gemini API. The quote check and the brief are plain code.
- Planning and a rough setup and Gemini part sketch began on 4 Dec. The main coding started on 5 Dec, after the build period opened.
- The project skeleton (pom.xml, Maven wrapper) was generated with Spring Initializr.