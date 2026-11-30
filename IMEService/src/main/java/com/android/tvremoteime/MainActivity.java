package com.android.tvremoteime;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.tvremoteime.server.RemoteServer;
import com.android.tvremoteime.adb.AdbHelper;
import com.zxt.dlna.dmr.ZxtMediaRenderer;

public class MainActivity extends Activity implements View.OnClickListener {

    private ImageView qrCodeImage;
    private TextView addressView;
    private EditText dlnaNameText;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        qrCodeImage = this.findViewById(R.id.ivQRCode);
        addressView = this.findViewById(R.id.tvAddress);
        dlnaNameText = this.findViewById(R.id.etDLNAName);

        this.setTitle(this.getResources().getString( R.string.app_name) + "  V" + AppPackagesHelper.getCurrentPackageVersion(this));
        dlnaNameText.setText(DLNAUtils.getDLNANameSuffix(this.getApplicationContext()));

        refreshQRCode();
        requestRuntimePermissions();
    }

    private static final int REQUEST_POST_NOTIFICATIONS = 1001;
    private static final String PREF_ALL_FILES_ASKED = "all_files_access_asked";

    /** Android 13+ needs POST_NOTIFICATIONS at runtime for the foreground
     *  service notification; Android 11+ file manager / downloads need
     *  all-files access (MANAGE_EXTERNAL_STORAGE), granted only from the
     *  system Settings page. */
    private void requestRuntimePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_POST_NOTIFICATIONS);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!android.os.Environment.isExternalStorageManager()) {
                SharedPreferences prefs =
                        PreferenceManager.getDefaultSharedPreferences(this);
                if (!prefs.getBoolean(PREF_ALL_FILES_ASKED, false)) {
                    prefs.edit().putBoolean(PREF_ALL_FILES_ASKED, true).apply();
                    Environment.toast(getApplicationContext(),
                            "文件管理与下载需要“所有文件访问权限”，请在设置中开启");
                    try {
                        Intent intent = new Intent(
                                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                        intent.setData(Uri.parse("package:" + getPackageName()));
                        startActivity(intent);
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }

    @Override
    public void onClick(View v) {
        // R fields are non-final in AGP 8, so switch on R.id does not compile;
        // use if-else instead.
        int id = v.getId();
        if (id == R.id.btnUseIME) {
                openInputMethodSettings();
                if(Environment.isEnableIME(this)){
                    Environment.toast(getApplicationContext(), "太棒了，您已经激活启用了" + getString(R.string.keyboard_name) +"输入法！");
                }
            } else if (id == R.id.btnSetIME) {
                if(!Environment.isEnableIME(this)) {
                    Environment.toast(getApplicationContext(), "抱歉，请您先激活启用" + getString(R.string.keyboard_name) +"输入法！");
                    openInputMethodSettings();
                    if(!Environment.isEnableIME(this)) return;
                }
                try {
                    ((InputMethodManager) getApplicationContext().getSystemService(Context.INPUT_METHOD_SERVICE)).showInputMethodPicker();
                }catch (Exception ignored) {
                    Environment.toast(getApplicationContext(), "抱歉，无法设置为系统默认输入法，请手动启动服务！");
                }
                if(Environment.isDefaultIME(this)){
                    Environment.toast(getApplicationContext(), "太棒了，" + getString(R.string.keyboard_name) +"已是系统默认输入法！");
                }
            } else if (id == R.id.btnStartService) {
                // Implicit service intents are banned since API 21 and
                // background starts are banned since API 26: use an
                // explicit intent with startForegroundService.
                Intent serviceIntent = new Intent(this, IMEService.class);
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(serviceIntent);
                    } else {
                        startService(serviceIntent);
                    }
                } catch (Exception ignored) {
                }
                if(!Environment.isDefaultIME(this)) {
                    if (AdbHelper.getInstance() == null) AdbHelper.createInstance();
                }
                Environment.toast(getApplicationContext(), "服务已手动启动，稍后可尝试访问控制端页面");
            } else if (id == R.id.btnSetDLNA) {
                DLNAUtils.setDLNANameSuffix(this.getApplicationContext(), dlnaNameText.getText().toString());
            }
        refreshQRCode();
    }
    private void openInputMethodSettings(){
        try {
            this.startActivityForResult(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS), 0);
        }catch (Exception ignored){
            Environment.toast(getApplicationContext(), "抱歉，无法激活启用输入法，请手动启动服务！");
        }
    }
    private void refreshQRCode(){
        String address = RemoteServer.getServerAddress(this);
        addressView.setText(address);
        qrCodeImage.setImageBitmap(QRCodeGen.generateBitmap(address, 150, 150));
    }




}
