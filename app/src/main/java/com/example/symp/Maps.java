package com.example.symp;



import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.yandex.mapkit.Animation;
import com.yandex.mapkit.MapKit;
import com.yandex.mapkit.MapKitFactory;
import com.yandex.mapkit.geometry.Point;
import com.yandex.mapkit.layers.ObjectEvent;
import com.yandex.mapkit.map.CameraPosition;
import com.yandex.mapkit.map.MapObjectCollection;
import com.yandex.mapkit.map.PlacemarkMapObject;
import com.yandex.mapkit.map.TextStyle;
import com.yandex.mapkit.mapview.MapView;
import com.yandex.mapkit.user_location.UserLocationLayer;
import com.yandex.mapkit.user_location.UserLocationObjectListener;
import com.yandex.mapkit.user_location.UserLocationView;
import com.yandex.runtime.image.ImageProvider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Maps extends AppCompatActivity implements UserLocationObjectListener {


    private String email;

    private static final String MAPKIT_API_KEY = "da219615-f605-4512-b342-a0058d11b8fc";
    private static final float DEFAULT_ZOOM = 14.0f;
    private static final int REQUEST_LOCATION_PERMISSION = 1001;

    private MapView mapView;
    private MapObjectCollection mapObjects;
    private UserLocationLayer userLocationLayer;

    private List<Hospital> hospitalList = new ArrayList<>();

    private boolean isCameraMoved = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);



        MapKitFactory.setApiKey(MAPKIT_API_KEY);
        MapKitFactory.initialize(this);

        setContentView(R.layout.activity_maps);

        email = getIntent().getStringExtra("email");
        Button make_an_appointment = findViewById(R.id.make_an_appointment);
        make_an_appointment.setOnClickListener(v -> {
            String url = "https://www.gosuslugi.ru/";
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        });



        TextView back = findViewById(R.id.backText);;

        back.setOnClickListener(v -> {
            Intent intent = new Intent(Maps.this, Mainscreen.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });

        mapView = findViewById(R.id.mapview);
        mapObjects = mapView.getMap().getMapObjects();

        hospitalListInit();

        // Получаем UserLocationLayer через MapKit и привязываем к mapView.getMapWindow()
        MapKit mapKit = MapKitFactory.getInstance();
        userLocationLayer = mapKit.createUserLocationLayer(mapView.getMapWindow());

        userLocationLayer.setVisible(true);
        userLocationLayer.setHeadingEnabled(true);
        userLocationLayer.setObjectListener(this);

        // Проверка разрешений
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);
        }


    }

    private void hospitalListInit() {
        hospitalList.add(new Hospital("Городская больница № 2", 45.031203, 39.019232));
        hospitalList.add(new Hospital("Городская клиническая больница № 1", 45.034844, 38.973654));
        hospitalList.add(new Hospital("Городская клиническая больница № 3", 45.016992, 39.030045));
        hospitalList.add(new Hospital("Краевая клиническая больница скорой медицинской помощи", 45.053593, 38.998589));
        hospitalList.add(new Hospital("Краевая больница № 3", 45.010385, 38.968300));
        hospitalList.add(new Hospital("Городская поликлиника № 15", 45.025359, 39.034651));
        hospitalList.add(new Hospital("Городская поликлиника № 16", 45.065982, 39.001978));
        hospitalList.add(new Hospital("Городская поликлиника № 3", 45.020368, 39.005748));
        hospitalList.add(new Hospital("Городская поликлиника № 11", 45.018764, 39.074863));
        hospitalList.add(new Hospital("Городская поликлиника № 27", 45.008780, 39.079387));
        hospitalList.add(new Hospital("Городская поликлиника № 26", 45.014664, 38.964028));
        hospitalList.add(new Hospital("Городская поликлиника № 7", 45.016268, 38.970814));
        hospitalList.add(new Hospital("Городская поликлиника № 17", 45.028923, 39.089943));
        hospitalList.add(new Hospital("Городская поликлиника № 4", 45.025893, 38.979861));
        hospitalList.add(new Hospital("Городская поликлиника № 10", 45.054047, 38.983129));


    }

    @Override
    public void onObjectAdded(@NonNull UserLocationView userLocationView) {
        if (!isCameraMoved) {
            Point userPosition = new Point(45.043308, 38.976341);
            mapView.getMap().move(
                    new CameraPosition(userPosition, DEFAULT_ZOOM, 0.0f, 0.0f),
                    new Animation(Animation.Type.SMOOTH, 1),
                    null);
            isCameraMoved = true;

            showNearestHospitals(userPosition, 5);
        }



        userLocationView.getPin().setIcon(
                ImageProvider.fromBitmap(getBitmapFromVector(R.drawable.ic_user_location))
        );

        userLocationView.getArrow().setIcon(
                ImageProvider.fromBitmap(getBitmapFromVector(R.drawable.ic_user_location))
        );
        userLocationView.getAccuracyCircle().setFillColor(0x330000FF); // semi-transparent blue
    }

    @Override
    public void onObjectRemoved(@NonNull UserLocationView userLocationView) {
        // Можно оставить пустым
    }

    @Override
    public void onObjectUpdated(@NonNull UserLocationView userLocationView, @NonNull ObjectEvent objectEvent) {
        // Можно оставить пустым
    }

    private void showNearestHospitals(Point userPoint, int maxCount) {
        mapObjects.clear();

        Collections.sort(hospitalList, new Comparator<Hospital>() {
            @Override
            public int compare(Hospital h1, Hospital h2) {
                double dist1 = distanceBetween(userPoint, new Point(h1.latitude, h1.longitude));
                double dist2 = distanceBetween(userPoint, new Point(h2.latitude, h2.longitude));
                return Double.compare(dist1, dist2);
            }
        });

        int count = Math.min(maxCount, hospitalList.size());

        for (int i = 0; i < count; i++) {
            Hospital hospital = hospitalList.get(i);
            Point point = new Point(hospital.latitude, hospital.longitude);

            PlacemarkMapObject placemark = mapObjects.addPlacemark(point);
            placemark.setIcon(ImageProvider.fromBitmap(getBitmapFromVector(R.drawable.ic_hospital)));
            placemark.setText(hospital.name);


            Point userpoint = new Point(45.045065, 38.975960);
            PlacemarkMapObject placemarkuser = mapObjects.addPlacemark(userpoint);
            placemarkuser.setIcon(ImageProvider.fromBitmap(getBitmapFromVector(R.drawable.ic_user_location)));

            placemark.addTapListener((mapObject, point1) -> {
                Toast.makeText(Maps.this, hospital.name, Toast.LENGTH_SHORT).show();
                return true;
            });
        }
    }

    private double distanceBetween(Point p1, Point p2) {
        double R = 6371000;
        double lat1 = Math.toRadians(p1.getLatitude());
        double lat2 = Math.toRadians(p2.getLatitude());
        double dLat = Math.toRadians(p2.getLatitude() - p1.getLatitude());
        double dLon = Math.toRadians(p2.getLongitude() - p1.getLongitude());

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(lat1) * Math.cos(lat2) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    private Bitmap getBitmapFromVector(@DrawableRes int drawableId) {
        androidx.core.graphics.drawable.DrawableCompat.setTint(
                ContextCompat.getDrawable(this, drawableId),
                ContextCompat.getColor(this, android.R.color.holo_red_dark));

        android.graphics.drawable.Drawable drawable = ContextCompat.getDrawable(this, drawableId);
        if (drawable == null) return null;

        Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
                drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);

        return bitmap;
    }

    @Override
    protected void onStart() {
        super.onStart();
        MapKitFactory.getInstance().onStart();
        mapView.onStart();
    }

    @Override
    protected void onStop() {
        mapView.onStop();
        MapKitFactory.getInstance().onStop();
        super.onStop();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                userLocationLayer.setVisible(true);
            } else {
                Toast.makeText(this, "Разрешение на геолокацию отклонено", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private static class Hospital {
        String name;
        double latitude;
        double longitude;

        Hospital(String name, double latitude, double longitude) {
            this.name = name;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }
}