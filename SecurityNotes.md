# Security Notes

## API Key Management

**Do not hardcode API keys in your source code.**

### Recommended Approaches:

1. **BuildConfig (for less sensitive keys):**
   - Store API keys in `local.properties` or environment variables
   - Access via `BuildConfig.AI_API_KEY` in your code
   - Add `local.properties` to `.gitignore`

2. **Android Keystore (for sensitive data):**
   - Use Android Keystore System for cryptographic keys
   - Provides hardware-backed security on supported devices

3. **EncryptedSharedPreferences (for sensitive configuration):**
   - Store encrypted key-value data using Jetpack Security library
   - Better than plain SharedPreferences for sensitive information

4. **Server-side API calls (most secure):**
   - Keep very sensitive API keys on your backend server
   - Use a secure proxy/gateway to handle external API calls
   - Your Android app calls your server, which then calls third-party APIs
   - Prevents key exposure even if app is decompiled

## Required Permissions

### AndroidManifest.xml

Add the following permissions:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

### Runtime Permissions

**Android 13+ (API 33+):** Request `POST_NOTIFICATIONS` permission at runtime before posting notifications.

Example:
```kotlin
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) 
        != PackageManager.PERMISSION_GRANTED) {
        ActivityCompat.requestPermissions(activity, 
            arrayOf(Manifest.permission.POST_NOTIFICATIONS), 
            REQUEST_CODE)
    }
}
```

## Best Practices

- Never commit API keys to version control
- Use ProGuard/R8 to obfuscate your code in production builds
- Implement certificate pinning for network security
- Use HTTPS for all network communications
- Regularly rotate API keys
- Monitor API usage for suspicious activity

