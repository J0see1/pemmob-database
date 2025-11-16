package com.example.database;

import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    EditText etNRP, etName;
    Button btnGet, btnGetAll, btnUpdate, btnDel, btnPost;
    TextView tvResult;
    SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNRP = findViewById(R.id.etNRP);
        etName = findViewById(R.id.etName);
        btnPost = findViewById(R.id.btnPost);
        btnGetAll = findViewById(R.id.btnGetAll);
        btnGet = findViewById(R.id.btnGet);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDel = findViewById(R.id.btnDel);
        tvResult = findViewById(R.id.tvResult);

        db = openOrCreateDatabase("DBSederhana", MODE_PRIVATE, null);
        db.execSQL("CREATE TABLE IF NOT EXISTS mahasiswa(nrp VARCHAR UNIQUE, nama VARCHAR);");

        btnPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nrp = etNRP.getText().toString();
                String nama = etName.getText().toString();
                if (!nrp.isEmpty() && !nama.isEmpty()) {
                    try {
                        db.execSQL("INSERT INTO mahasiswa(nrp, nama) VALUES('" + nrp + "', '" + nama + "');");
                        Toast.makeText(MainActivity.this, "Data Saved", Toast.LENGTH_SHORT).show();
                        clearFields();
                    } catch (SQLException e) {
                        Toast.makeText(MainActivity.this, "Duplicate NRP. Data not saved.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "NRP or Name cannot be empty", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnGetAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateDataDisplay();
            }
        });

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nrp = etNRP.getText().toString();
                String nama = etName.getText().toString();
                if (!nrp.isEmpty() && !nama.isEmpty()) {
                    db.execSQL("UPDATE mahasiswa SET nama='" + nama + "' WHERE nrp='" + nrp + "';");
                    Toast.makeText(MainActivity.this, "Data Updated", Toast.LENGTH_SHORT).show();
                    clearFields();
                } else {
                    Toast.makeText(MainActivity.this, "NRP and Name must be filled", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnDel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nrp = etNRP.getText().toString();
                if (!nrp.isEmpty()) {
                    db.execSQL("DELETE FROM mahasiswa WHERE nrp='" + nrp + "';");
                    Toast.makeText(MainActivity.this, "Data Deleted", Toast.LENGTH_SHORT).show();
                    clearFields();
                } else {
                    Toast.makeText(MainActivity.this, "Enter NRP to delete data", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnGet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nrp = etNRP.getText().toString();
                if (!nrp.isEmpty()) {
                    getSpecificData(nrp);
                } else {
                    Toast.makeText(MainActivity.this, "Enter NRP to get specific data", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void clearFields() {
        etNRP.setText("");
        etName.setText("");
    }

    private void updateDataDisplay() {
        Cursor cursor = db.rawQuery("SELECT * FROM mahasiswa", null);
        if (cursor.getCount() > 0) {
            StringBuilder data = new StringBuilder();
            while (cursor.moveToNext()) {
                data.append("NRP: ").append(cursor.getString(0))
                        .append(", Nama: ").append(cursor.getString(1))
                        .append("\n");
            }
            tvResult.setText(data.toString());
        } else {
            tvResult.setText("No data found");
        }
        cursor.close();
    }

    private void getSpecificData(String nrp) {
        Cursor cursor = db.rawQuery("SELECT * FROM mahasiswa WHERE nrp='" + nrp + "'", null);
        if (cursor.getCount() > 0) {
            cursor.moveToFirst();
            String data = "NRP: " + cursor.getString(0) + ", Nama: " + cursor.getString(1);
            tvResult.setText(data);
        } else {
            tvResult.setText("No data found for NRP: " + nrp);
        }
        cursor.close();
    }
}
