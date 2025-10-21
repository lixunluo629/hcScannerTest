package com.hc.hcscandemon1;

import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.os.Vibrator;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hc.pda.HcPowerCtrl;
import com.nlscan.nlsdk.NLDevice;
import com.nlscan.nlsdk.NLDeviceStream;

public class MainActivity extends AppCompatActivity implements NLDeviceStream.NLUartListener {

    private NLDeviceStream ds = new NLDevice(NLDeviceStream.DevClass.DEV_UART);
    private String path = "/dev/ttyS1";
    private String TAG = "TAG";
    private int baudrate = 9600;
    HcPowerCtrl ctrl = new HcPowerCtrl();
    ScrollView scrollView;
    TextView textView;
    public static SoundPool mSoundPool;
    public static Vibrator vibrator;
    public static int soundId = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        scrollView = findViewById(R.id.sv_scroll);
        textView = findViewById(R.id.tv_result);
        initSound();
    }

    @Override
    protected void onResume() {
        super.onResume();
        openScan115200();

    }


    private void openScan115200() {
        if (ctrl == null) {
            ctrl = new HcPowerCtrl();
        }
        ctrl.scanTrig(1);
        ctrl.scanPower(1);
        ctrl.scanWakeup(1);
        ctrl.scanPwrdwn(1);
        ctrl.scanTrig(0);
        SystemClock.sleep(100);
        boolean open = ds.open(path, baudrate, this);
        boolean b = ds.setConfig("@SCNTCE1");//设置指令模式
        boolean b1 = ds.setConfig("@232BAD8");//设置115200
        Log.e(TAG, "设置指令模式: " + b );
        Log.e(TAG, "设置115200: " + b1 );
        if (open) {
            ds.close();
            SystemClock.sleep(50);
            boolean open2 = ds.open(path, 115200, this);
            toast("初始化成功！"+open2);
        } else {
            toast("初始化失败！");
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.e("TAG", "onPause: ");
        closeScan();
    }

    private void closeScan() {
        ctrl.scanPower(0);
        ds.stopScan();
        ds.close();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (event.getRepeatCount() == 0) {
            Log.e(TAG, "onKeyDown: " + keyCode);
            if (keyCode == 288 || keyCode == 286 || keyCode == 287 || keyCode == 290) {
                scanD();
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    private void scanD() {
//        ctrl.scanTrig(1);
//        ctrl.scanPower(1);
//        ctrl.scanWakeup(1);
//        ctrl.scanPwrdwn(1);
//        ctrl.scanTrig(0);
        ds.startScan();
    }

    private byte[] barcodeBuff = new byte[2 * 1024];

    @Override
    public void actionRecv(byte[] RecvBuff, int len) {
        if (RecvBuff != null) {
            System.arraycopy(RecvBuff, 0, barcodeBuff, 0, len);
            String barcode = new String(barcodeBuff, 0, len);
            Log.e(TAG, "actionRecv: " + barcode);
            mSoundPool.play(soundId, 1, 1, 0, 0, (float) 1.0);
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    textView.append(barcode + "\n-----------------------------------------长度 " +barcode.length()+
                            "\n");
                    scrollToBottom(scrollView, textView);
                }
            });
        } else {
            Log.e(TAG, "actionRecv: 返回数据null");
        }
    }


    private void toast(String msg) {
        Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
    }

    public void scrollToBottom(final View scroll, final View inner) {
        Handler mHandler = new Handler();
        mHandler.post(new Runnable() {
            public void run() {
                if (scroll == null || inner == null) {
                    return;
                }
                int offset = inner.getMeasuredHeight() - scroll.getHeight();
                if (offset < 0) {
                    offset = 0;
                }
                scroll.scrollTo(0, offset);
            }
        });
    }

    private void initSound() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {

            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build();
            mSoundPool = new SoundPool.Builder().setMaxStreams(1)
                    .setAudioAttributes(audioAttributes)
                    .build();
        } else {
            mSoundPool = new SoundPool(1, AudioManager.STREAM_SYSTEM, 10);
        }
        vibrator = (Vibrator) this.getSystemService(this.VIBRATOR_SERVICE);
        soundId = mSoundPool.load(getApplicationContext(), R.raw.dingdj5, 10);
    }

    public void clear(View view) {
        textView.setText("");

    }

    public void scan(View view) {
        scanD();
    }
}