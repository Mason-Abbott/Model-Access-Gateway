# Model-Access-Gateway

Model-Access-Gateway is a Java 21 policy and rate-limiting gateway that sits in front of a local model service (**fLLM**) to regulate incoming traffic and protect downstream capacity. Acting as an HTTP/1.1 server to callers and a protocol client to backend services, it frames raw TCP byte streams into complete HTTP/1.1 requests, queries an **RFC 868** time server to establish a shared 60-second window, queries **WHOIS** for caller tier limits (`3` attempts for `DEFAULT`/unknown callers; `10` for `REGISTERED` callers) and **Redis** (`RESP2` atomic `INCR`) concurrently for attempt counts, and enforces fail-closed admission (`attemptNumber <= limit(tier)`)—forwarding allowed requests to **fLLM** or returning `HTTP 429 Too Many Requests`.

## What I Built vs. Provided Scaffold
* **What I Built:** I implemented inbound/outbound HTTP/1.1 request and response framing and gateway admission/error handling in `Gateway.java`, along with the protocol client implementations in `TimeClient.java`, `WhoisClient.java`, and `RedisClient.java` and socket/resource cleanup on error paths.
* **Provided Scaffold:** The starter listener/executor setup, local mock services under `services/` (RFC 868 Time, WHOIS, Redis RESP2, and `services/fllm/eliza-provider.jar`), `start.sh`, and `PROMPT.md` were provided as part of the coursework scaffold.

## Build & Run
Requires Java 21 or newer and Bash.

Start the provided local backend services (press `Ctrl-C` to stop them):
./start.sh

In another terminal, compile and run the gateway (`http://127.0.0.1:8080/chat`):
javac -Xlint:all -Werror -d out Gateway.java TimeClient.java WhoisClient.java RedisClient.java
java -cp out Gateway

Send a test request:
curl -i \
  -X POST \
  -H "X-User-ID: alice" \
  -H "Content-Type: text/plain" \
  --data "How are you today?" \
  http://127.0.0.1:8080/chat


