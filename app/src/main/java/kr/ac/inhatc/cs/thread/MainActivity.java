package kr.ac.inhatc.cs.thread;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;

import kr.ac.inhatc.cs.thread.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
//레이아웃을 정보 관리를 위한 변수
    private ActivityMainBinding myBinding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        //레이아웃을 activity에 설정
        //myBinding 초기화
        myBinding = DataBindingUtil.setContentView(this, R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        myBinding.container1.setVisibility(View.VISIBLE);
        myBinding.container2.setVisibility(View.INVISIBLE);
        
        myBinding.button.setOnClickListener(v -> {
            //계산 시작
            //스레드 만들어서 별도로 계산
            Log.i("MyThread", "스레드 시작한다.");
            //Work 스레드가 UI 스레드에 정보(내용)을 전달하는 촌로 만들기
            Handler handler = new Handler(Looper.getMainLooper());
            new Thread(() -> {
                int sum = 0;
                int i = 1;
                
                handler.post(() -> {
                    //ui스레드에 container1을 감추고 container2를 보이게
                    myBinding.container1.setVisibility(View.INVISIBLE);
                    myBinding.container2.setVisibility(View.VISIBLE);
                });
                while(true){
                    int finalI = i;
                    handler.post(()-> {
                        //work 스레드에서 ui스레드에 전달하는 내용
                        myBinding.progressBar.setProgress(finalI / 100);
                        String temp = String.valueOf(finalI /100) + "%";
                        myBinding.textView.setText(temp);
                    });

                    //ui스레드를 손댈 때는 handler.post()를 통해서만 가능하다
                   /* myBinding.progressBar.setProgress(i / 100);
                    myBinding.textView.setText(String.valueOf(i/100) + "%");*/
                    sum +=i++;
                    try {
                        Thread.sleep(1);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    if(i % 2000 == 0) Log.i("MyThread", "i =" + i);
                    if(i>10000) break;

                }//end of while
                //계산 결과를 ui스레드에 전달해야 한다
                int finalSum = sum;
                handler.post(() -> {
                    //합계 계산 결과를 UI 스레드에 표시
                    myBinding.textView3.setText(String.valueOf(finalSum));
                    //ui스레드에 container1을 보이고 container2를 감추기
                    myBinding.container1.setVisibility(View.VISIBLE);
                    myBinding.container2.setVisibility(View.INVISIBLE);
                });
            }).start();
        });
    }
}