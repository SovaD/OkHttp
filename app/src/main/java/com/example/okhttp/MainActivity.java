package com.example.okhttp;

import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "key";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

//        testGetOkhttp();
//        testPostOkhttp();
//        logs();
        testRetrofit();
    }

    void testGetOkhttp() {
        // 1️⃣ Создаём клиент — главный объект OkHttp, через который идут все запросы
        OkHttpClient client = new OkHttpClient();

// 2️⃣ Формируем запрос. В нём указываем, куда (URL) и что (метод GET)
        Request request = new Request.Builder()
                .url("https://jsonplaceholder.typicode.com/posts/1") // URL ресурса
                .build(); // GET — метод по умолчанию

// 3️⃣ Отправляем запрос асинхронно, чтобы не блокировать UI-поток
        client.newCall(request).enqueue(new Callback() {
            // Если ошибка сети (например, нет интернета)
            @Override
            public void onFailure(Call call, IOException e) {
               Log.e(TAG,"Ошибка запроса: " + e.getMessage());
            }

            // Если сервер ответил
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) { // код 200–299
                    String json = response.body().string(); // читаем JSON из тела
                    Log.i(TAG,"Ответ от сервера: " + json);
                }
            }
        });

    }

    void testPostOkhttp() {
        OkHttpClient client = new OkHttpClient();

// Создаём JSON, который отправим
        String json = "{ \"title\": \"New Post\", \"body\": \"Created via OkHttp\", \"userId\": 1 }";

// Оборачиваем JSON в RequestBody
        RequestBody body = RequestBody.create(
                json, // данные
                MediaType.parse("application/json") // тип контента
        );

// Собираем POST-запрос
        Request request = new Request.Builder()
                .url("https://jsonplaceholder.typicode.com/posts") // куда отправляем
                .post(body) // указываем, что метод — POST
                .build();

// Отправляем запрос
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                e.printStackTrace(); // ошибка сети
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                Log.i("key", "Ответ от сервера: " + response.body().string());
            }
        });
    }

    void logs() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(interceptor)
                .build();

        Request request = new Request.Builder()
                .url("https://jsonplaceholder.typicode.com/posts")
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onResponse(okhttp3.Call call, okhttp3.Response response) throws IOException {
                Log.i("key", "Код ответа: " + response.code());
                Log.i("key", "Ответ: " + response.body().string());
            }

            @Override
            public void onFailure(okhttp3.Call call, IOException e) {
                e.printStackTrace();
            }
        });
    }

    void testRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://jsonplaceholder.typicode.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService api = retrofit.create(ApiService.class);

// Пример: получить все посты
        api.getPosts().enqueue(new retrofit2.Callback<List<Post>>() {
            @Override
            public void onResponse(retrofit2.Call<List<Post>> call, retrofit2.Response<List<Post>> response) {
                if (response.isSuccessful()) {
                    List<Post> posts = response.body();
                    for (Post post : posts) {
                        Log.i("key", "Title:" + post.title);
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<List<Post>> call, Throwable t) {
                t.printStackTrace();
            }
        });
    }
}