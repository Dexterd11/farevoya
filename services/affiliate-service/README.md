# Affiliate Service

Builds outbound affiliate links for supported booking providers. It does not search flights or process bookings.

## Endpoint

`GET /api/v1/affiliate/getLink`

Required parameters: `provider` (`KIWI` or `AVIASALES`), `origin`, `destination`, and `departureDate` (`YYYY-MM-DD`). Optional parameters are `returnDate`, `adults`, `currency`, and `trackingId`.

The shared partner ID is configured with `AFFILIATE_PARTNER_ID` and defaults to `770480`. Kiwi links wrap an encoded `kiwi.com/deep` URL in the Travelpayouts click URL, using the partner ID and optional `trackingId` as `shmarker=<partnerId>.<subId>`. Aviasales links use the `/search/PARAMS` format, where dates are `DDMM` and passenger/class data is appended as documented by Aviasales, with the partner ID and optional `trackingId` attached to `marker`.
