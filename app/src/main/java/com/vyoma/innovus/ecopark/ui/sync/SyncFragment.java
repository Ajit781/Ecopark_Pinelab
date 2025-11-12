package com.vyoma.innovus.ecopark.ui.sync;

import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;

import com.vyoma.innovus.ecopark.R;

public class SyncFragment extends Fragment {

    private SyncViewModel syncViewModel;
    private TextView tv_unSyncData;
    private Button btnSync;
    ProgressDialog progressBar;
    private int progressBarStatus = 0;
    private Handler progressBarHandler = new Handler();
    private long fileSize = 0;
    private String name="", title="";


    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        syncViewModel =
                ViewModelProviders.of(getActivity()).get(SyncViewModel.class);
        View root = inflater.inflate(R.layout.fragment_sync, container, false);
        tv_unSyncData = root.findViewById(R.id.tv_unSyncData);
        btnSync = root.findViewById(R.id.btnSync);
        btnSync.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new Asyn_Task().execute();
            }
        });

        final TextView textView = root.findViewById(R.id.text_send);
        syncViewModel.getText().observe(getActivity(), new Observer<String>() {
            @Override
            public void onChanged(@Nullable String s) {
                textView.setText(s);
            }
        });
        return root;
    }

    private void startSyncingProgress() {

    }

    class Asyn_Task extends AsyncTask<Void, Void, Void> {
        private final ProgressDialog dialog = new ProgressDialog(getActivity());

        @Override
        protected Void doInBackground(Void... param) {
            // TODO Auto-generated method stub
         //   name=params[0]; //Like
           // title=params[1];

            return null;
        }

        // can use UI thread here
        protected void onPreExecute() {
            this.dialog.setMessage("Loading...");
            this.dialog.setCancelable(false);
            this.dialog.show();
        }

        @Override
        protected void onPostExecute(Void result) {

            if (this.dialog.isShowing()) {
                this.dialog.dismiss();
            }
        }
    }
}