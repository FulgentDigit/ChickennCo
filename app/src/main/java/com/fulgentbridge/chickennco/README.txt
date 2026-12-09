Chicken & Co missing Java activities - package com.fulgentbridge.chickennco

Files included:
ApiClient.java, LoginActivity.java, RegisterActivity.java, CheckoutActivity.java,
OrderHistoryActivity.java, OrderDetailsActivity.java, MusicActivity.java, CustomOrderActivity.java

Installation:
1. Copy all .java files into app/src/main/java/com/fulgentbridge/chickennco/
2. Add the activity declarations and INTERNET permission shown in AndroidManifest_additions.txt.
3. API root is configured in ApiClient.java as https://uhd.com.ng/chickennco/api/
4. These are starter-native activities using the endpoint names supplied in project context.

Important integration limits:
- Login API is expected to accept email and/or phone plus password and return a token.
- JSON wrapper expected to return success:true and a token field for auth.
- Checkout sends product_id and quantity, delivery address, zero delivery fee, cash payment.
- Checkout does not accept menu dishes with ID 0: database product IDs are required.
- MusicActivity fetches track metadata and shows returned URL; it is not a full audio playback service.
- AndroidManifest declarations must be added, not replace the existing manifest.
