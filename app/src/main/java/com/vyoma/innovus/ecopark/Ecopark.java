package com.vyoma.innovus.ecopark;

import android.app.Application;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.crashlytics.android.Crashlytics;
import com.pax.dal.IDAL;
import com.pax.neptunelite.api.NeptuneLiteUser;

import io.fabric.sdk.android.Fabric;

public class Ecopark extends Application {

    private static Context appContext;
    private static IDAL dal;
    @Override
    public void onCreate() {
        super.onCreate();
      //  Fabric.with(this, new Crashlytics());
        try{

            appContext = getApplicationContext();
            dal = getDal();
        }catch (Exception e){
            e.printStackTrace();
        }

    }
    public static IDAL getDal(){
        if(dal == null){
            try {
                long start = System.currentTimeMillis();
                dal = NeptuneLiteUser.getInstance().getDal(appContext);
                Log.i("Test","get dal cost:"+(System.currentTimeMillis() - start)+" ms");
                Log.i("Test",dal.toString());
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(appContext, "error occurred,DAL is null.", Toast.LENGTH_LONG).show();
            }
        }
        return dal;
    }
}
