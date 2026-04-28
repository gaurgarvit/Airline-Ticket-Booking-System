# Stripe CLI Setup for Local Webhook Testing

To test webhooks locally with Stripe, you will need to use the Stripe CLI to forward events from Stripe to your local `payment-service`.

## 1. Install Stripe CLI
If you haven't already, download the Stripe CLI from the official documentation:
[Stripe CLI Installation](https://stripe.com/docs/stripe-cli)

### Windows (Using Scoop or Chocolatey)
```powershell
scoop install stripe
# or
choco install stripe-cli
```

## 2. Login to Stripe
Once installed, authenticate the CLI with your Stripe account:
```powershell
stripe login
```
This will open a browser window asking you to authorize the CLI.

## 3. Forward Webhook Events
To forward webhook events (like successful payments or failures) to your locally running `payment-service` (on port 8087), run the following command in a new terminal window:

```powershell
stripe listen --forward-to localhost:8087/payments/webhook
```

## 4. Configure Webhook Secret
When you start the `stripe listen` command, the CLI will output a local webhook signing secret in the terminal. It will look like this:

`> Ready! Your webhook signing secret is whsec_...`

1. Copy this `whsec_...` secret.
2. Open `d:\Capegemini\AirFlee\payment-service\src\main\resources\application.yml`.
3. Replace the `whsec_placeholder` value under `stripe.webhook.secret` with the copied secret.
4. Restart your `payment-service`.

## 5. Trigger Test Events
You can use the CLI to trigger test events to see how your system responds. Open another terminal and run:

```powershell
# Simulate a successful payment
stripe trigger payment_intent.succeeded

# Simulate a failed payment
stripe trigger payment_intent.payment_failed
```

Check the logs of your `payment-service` and `booking-service` to verify that the webhook was received and processed successfully!
