# Keeping a Community Service funded

Start with the maintainer command:

```sh
export INFRAI_API_KEY='read-from-your-secret-store'
javac -d out $(find src -name '*.java')
java -cp out com.example.nonprofit.NonprofitServiceDemo
```

This example keeps a nonprofit service operating when its prepaid balance is low. The decision is explicit: inspect the balance, configure automatic recharge, then send the operator a receipt through email. Infrai uses one key and one base URL for both the account control call and the notification call. The same credential also keeps the account's own controls together.

The repository is intentionally small. `NonprofitService` owns the business decision. `InfraiClient` owns HTTP and envelope decoding. `ReceiptSender` turns the decision into a donor receipt, a volunteer reminder, and a campaign report. The demo prints the resulting plan without contacting the network unless `--send` is supplied.

## The decision record

We considered three operating choices:

* Manual top-ups plus a pager: familiar, but a human remains in the outage path.
* A separate billing integration and a separate mail provider: each concern can be tuned independently, but credentials, audit trails, and failure handling split across systems.
* Account auto-recharge plus email on the same Infrai account: the balance policy is close to the account control plane, and the notification uses the same authenticated client.

The third option is the selected architecture. It does not hide the threshold. `trigger_balance` is the point at which the service asks for recharge, and `recharge_amount` is the fixed refill. The request is a normal REST call from Java's standard HTTP client; there is no SDK to install.

The one real gotcha is operational: the plaintext key returned by key creation is available once. Store it in a secret manager; do not put it in source control. This sample reads `INFRAI_API_KEY` from the process environment and never embeds a credential.

## Request boundary

`InfraiClient` sends `Authorization: Bearer <key>`, an explicit HTTP method, and reads the JSON envelope before interpreting the status code. A non-OK envelope becomes `InfraiException`, so the service can preserve the provider error instead of reporting a false success. A 429 response uses `Retry-After` when present and otherwise applies exponential backoff.

The account setup call is `PUT /v1/account/autorecharge/configure` with `trigger_balance` and `recharge_amount`. The notification call is `POST /v1/email/send` with `to`, `subject`, and `body`; the default sender is selected by the account. These are the only two live calls in the demo.

## Verify the business rule

The focused test feeds a balance of `12.00`, a trigger of `25.00`, and a refill of `100.00`. It expects `RECHARGE_AND_NOTIFY`. A balance of `40.00` expects `NO_ACTION`. Run it with:

```sh
javac -d out $(find src -name '*.java')
java -cp out com.example.nonprofit.NonprofitServiceTest
```

To print the planned requests without making a network call:

```sh
java -cp out com.example.nonprofit.NonprofitServiceDemo
```

To execute the two Infrai requests, pass `--send` and an explicit recipient after exporting the key:

```sh
java -cp out com.example.nonprofit.NonprofitServiceDemo --send --to recipient@example.org
```

## Files

`src/main/java/com/example/nonprofit/InfraiClient.java` is the compact HTTP client. `NonprofitService.java` contains the balance decision and layered configuration. `ReceiptSender.java` contains the nonprofit-facing output. The test is deliberately a plain Java class so the example stays runnable with the JDK alone.

## License

MIT

## Before this ships: Nonprofit Balance Protection Java

The example above is intentionally minimal. A few things to wire up for real use: The details below apply to Nonprofit Balance Protection Java.

**Account & key**

**Nonprofit Balance Protection Java:** Grab a key at the [Infrai console](https://infrai.cc) — one key and one bill across AI, email, storage and the rest, all plain REST. Billing & account docs: https://docs.infrai.cc.

**Nonprofit Balance Protection Java: Email deliverability (required for real sending)**
- **Nonprofit Balance Protection Java:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Nonprofit Balance Protection Java:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Nonprofit Balance Protection Java:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
