package com.example.infopallet;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.infopallet.databinding.ActivityMainBinding;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if(isGranted){
                    showCamera();
                }else{
                    // Do something
                }
            });
private ActivityResultLauncher<ScanOptions> barCodeLauncher = registerForActivityResult(new ScanContract(), result ->
{
    if(result.getContents() == null){
        Toast.makeText(this,"Cancelled", Toast.LENGTH_SHORT);
    }else{
        setResult(result.getContents());
    }
});

    private void setResult(String contents) {
        binding.folioAfter.setText(contents);
    }

    private void showCamera() {
        ScanOptions options = new ScanOptions();
        options.setDesiredBarcodeFormats(ScanOptions.CODE_128);
        options.setPrompt("Escanea el código");
        options.setCameraId(0);
        options.setBeepEnabled(false);
        options.setBarcodeImageEnabled(true);
        options.setOrientationLocked(false);

        barCodeLauncher.launch(options);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initBinding();
        initViews();
        EditText folioAfterNumber = (EditText) findViewById(R.id.folioAfter);
        Button checkeo = findViewById(R.id.buttonFolio);
        TextView cliente = (TextView) findViewById(R.id.clienteFolio);
        TextView productor = (TextView) findViewById(R.id.productorFolio);
        TextView csg = (TextView) findViewById(R.id.CSGFolio);
        TextView sdp = (TextView) findViewById(R.id.SDPFolio);
        TextView especie = (TextView) findViewById(R.id.especieFolio);
        TextView variedad = (TextView) findViewById(R.id.variedadFolio);
        TextView proceso = (TextView) findViewById(R.id.procesoFolio);
        TextView fecha = (TextView) findViewById(R.id.fechaFolio);
        TextView tipo = (TextView) findViewById(R.id.tipoFolio);
        TextView embalaje = (TextView) findViewById(R.id.embalajeFolio);
        TextView etiqueta = (TextView) findViewById(R.id.etiquetaFolio);
        TextView categoria = (TextView) findViewById(R.id.categoriaFolio);
        TextView calibre = (TextView) findViewById(R.id.calibreFolio);
        TextView cajas = (TextView) findViewById(R.id.cajasFolio);
        checkeo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String folio = folioAfterNumber.getText().toString();
                if(folio.isEmpty()){
                    Toast.makeText(MainActivity.this, "Favor ingrese o escanee un pallet", Toast.LENGTH_SHORT).show();
                }else{
                    RequestQueue queue = Volley.newRequestQueue(getApplicationContext());
                    String url = "http://192.168.10.107:80/info_pallet/data/info_pallet.php";
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                            new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    // Display the first 500 characters of the response string.
                                    try {
                                        JSONArray jsonArray = new JSONArray(response);
                                        JSONObject jsonObject = jsonArray.getJSONObject(0);
                                        if(jsonObject.getBoolean("error")){
                                            Toast.makeText(MainActivity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                                            folioAfterNumber.setText("");
                                        }else{
                                            cliente.setText(jsonObject.getString("cliente"));
                                            productor.setText(jsonObject.getString("productor"));
                                            csg.setText(jsonObject.getString("csg"));
                                            sdp.setText(jsonObject.getString("sdp"));
                                            especie.setText(jsonObject.getString("especie"));
                                            variedad.setText(jsonObject.getString("variedad"));
                                            proceso.setText(jsonObject.getString("orden"));
                                            fecha.setText(jsonObject.getString("fecha_emba"));
                                            tipo.setText(jsonObject.getString("tipo"));
                                            embalaje.setText(jsonObject.getString("embalaje"));
                                            etiqueta.setText(jsonObject.getString("etiqueta"));
                                            categoria.setText(jsonObject.getString("categoria"));
                                            calibre.setText(jsonObject.getString("calibre"));
                                            cajas.setText(jsonObject.getString("cajas"));
                                        }

                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            folioAfterNumber.setText("No funciona");
                        }
                    }){
                        protected Map<String, String> getParams(){
                            Map<String, String> paramV = new HashMap<>();
                            paramV.put("folio", folio);
                            return paramV;
                        }
                    };
                    queue.add(stringRequest);
                }
            }
        });
    }
    private void initViews() {
        binding.fab.setOnClickListener(view -> {
            checkPermissionAndShowActivity(this);
        });
    }

    private void checkPermissionAndShowActivity(Context context) {
        if(ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_DENIED) {
            showCamera();
        }
        else if(shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)){
            Toast.makeText(context, "Camera permission required", Toast.LENGTH_SHORT).show();
        }else{
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void initBinding() {
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
    }
}