# BriefReady

Paste a vague client request. BriefReady shows what is confirmed, unclear or missing, each with a quote from the client's own words. It also gives an editable draft brief, a checklist, and questions to send back to the client. Nothing is stored, and there is no login.

**Live demo:** https://briefready-1-ted1.onrender.com/

## How it works
- The AI (Google Gemini) returns only a status and a short quote for each of 12 fixed project decisions.
- The backend checks that every quote really appears in the pasted text (ignoring capital letters and extra spaces). Anything it cannot find becomes Missing.
- The brief, checklist and questions are built by plain Java code from the checked items. The AI never writes them.
- Gemini still decides the status label (Confirmed or Unclear). The code only checks the quote, and downgrades a Confirmed item if Gemini itself listed that wording as vague. A person should check every point.

## Stack
Java 21, Spring Boot 4, plain HTML/CSS/JavaScript (no frameworks), Google Gemini API (`gemini-3.5-flash-lite`). Hosted on Render (free tier) from the Dockerfile.

## Run locally
Set `GEMINI_API_KEY` and `GEMINI_MODEL`, then:

    ./mvnw spring-boot:run

Open http://localhost:8080. Run the tests with `./mvnw test`.

Sample test script and results are in `samples/`.

## Challenges
- **Gemini region:** the API rejected requests from the first server region we tried (Singapore). We moved the host to US West.
- **Busy model:** larger Gemini models timed out or returned "high demand" errors. We use `gemini-3.5-flash-lite` and retry up to 3 times.
- **Wrong labels:** the model sometimes marked vague words such as "modern" as Confirmed. The code now downgrades those to Unclear.
- **Free hosting:** the first request after idle time can take up to a minute.
- **Free hosting sleep:** Render's free tier sleeps after 15 minutes idle, so the first visit was slow. We set a cron job to call `/api/health` every 10 minutes, which keeps the service awake.

## Known limits
- Gemini's labels can be wrong. The quote check stops invented text, not wrong labels.
- The cron ping keeps the free host awake, but it is a workaround. If the host restarts or the free tier changes, the first request can be slow again.
- Only English and a few Hinglish requests have been tested. Hindi in Devanagari has not.
- No freelancer feedback has been collected yet.

## AI disclosure
- I planned the project: the problem, the product idea, the fixed list of 12 decisions, and the rule that AI only finds evidence while code checks every quote.
- I wrote the specification and design rules, and directed how the backend and frontend should work, including several changes I asked for during the build.
- AI was used as a coding assistant to write most of the code from that specification. I reviewed the code, ran it, tested it, and asked for changes where it did not match what I wanted.
- The review itself uses Google's Gemini API.
- The project skeleton (pom.xml, Maven wrapper) was generated with Spring Initializr.
- Planning began on 4 Dec. The main coding started on 5 Dec, after the build period opened.