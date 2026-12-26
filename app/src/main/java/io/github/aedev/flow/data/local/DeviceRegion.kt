package io.github.aedev.flow.data.local

import android.content.Context
import android.telephony.TelephonyManager
import java.util.Locale

/**
 * The country the phone is in, for a viewer who has not picked a content country: the mobile
 * network's, then the SIM's, then the language setting's. Needs no location permission.
 */
internal fun deviceRegion(context: Context): String {
    val telephony = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
    return listOf(telephony?.networkCountryIso, telephony?.simCountryIso, Locale.getDefault().country)
        .firstOrNull { it?.length == 2 }
        ?.uppercase(Locale.ROOT)
        ?: "US"
}
