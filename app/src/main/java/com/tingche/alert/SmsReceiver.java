package com.tingche.alert;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Telephony;
import android.telephony.SmsMessage;

import java.util.List;

public class SmsReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) {
            return;
        }
        Bundle bundle = intent.getExtras();
        if (bundle == null) return;
        Object[] pdus = (Object[]) bundle.get("pdus");
        if (pdus == null) return;

        String sender = null;
        StringBuilder body = new StringBuilder();
        String format = bundle.getString("format");
        for (Object pdu : pdus) {
            SmsMessage msg = SmsMessage.createFromPdu((byte[]) pdu, format);
            if (sender == null) sender = msg.getOriginatingAddress();
            if (msg.getMessageBody() != null) body.append(msg.getMessageBody());
        }

        if (!isTrafficPoliceSms(context, sender, body.toString())) return;

        // 免打扰时段内不响铃
        if (ConfigStore.isInDnd(context)) return;

        Intent service = new Intent(context, AlertService.class);
        service.putExtra("sender", sender);
        service.putExtra("body", body.toString());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(service);
        } else {
            context.startService(service);
        }
    }

    private boolean isTrafficPoliceSms(Context context, String number, String text) {
        if (!ConfigStore.isEnabled(context)) return false;

        String prefix = ConfigStore.getNumberPrefix(context);
        List<String> keywords = ConfigStore.getKeywords(context);

        boolean numOk = prefix.isEmpty() || (number != null && number.startsWith(prefix));

        boolean kwOk;
        if (keywords.isEmpty()) {
            kwOk = true;
        } else {
            kwOk = false;
            if (text != null) {
                for (String k : keywords) {
                    if (text.contains(k)) {
                        kwOk = true;
                        break;
                    }
                }
            }
        }
        return numOk && kwOk;
    }
}
