package com.vyoma.innovus.ecopark;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class UninstallReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String[] packageNames = intent.getStringArrayExtra("android.intent.extra.PACKAGES");

        if(packageNames!=null){
            for(String packageName: packageNames){
                if(packageName!=null && packageName.equals("com.vyoma.innovus.ecopark")){
                    // start your activity here and ask the user for the password
                }
            }
        }
    }
}
