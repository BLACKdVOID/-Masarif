package com.masarif.app;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import org.json.JSONArray;

@CapacitorPlugin(
    name = "MasarifSms",
    permissions = { @Permission(strings = { android.Manifest.permission.RECEIVE_SMS }, alias = "sms") }
)
public class MasarifSmsPlugin extends Plugin {

    @PluginMethod
    public void setSenders(PluginCall call) {
        SmsStore.setSenders(getContext(), call.getString("senders", ""));
        call.resolve();
    }

    @PluginMethod
    public void getPending(PluginCall call) {
        JSObject res = new JSObject();
        JSONArray arr = SmsStore.getPending(getContext());
        res.put("messages", arr);
        call.resolve(res);
    }

    @PluginMethod
    public void clearPending(PluginCall call) {
        JSArray ids = call.getArray("ids");
        if (ids != null) SmsStore.clear(getContext(), ids);
        call.resolve();
    }
}
