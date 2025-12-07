package com.example.moneytracker_alexiscastillo;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class CategoriesActivity extends AppCompatActivity {

    EditText etId, etName, etType;
    ImageView imgIcon;
    Button btnSelectIcon, btnAdd, btnUpdate, btnDelete, btnSearch;
    ListView listView;

    DBHelper db;
    Uri selectedImageUri = null;
    Integer loadedCategoryId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        db = new DBHelper(this);

        etId = findViewById(R.id.edtCatId);
        etName = findViewById(R.id.edtCatName);
        etType = findViewById(R.id.edtCatType);
        imgIcon = findViewById(R.id.imgIcon);
        btnSelectIcon = findViewById(R.id.btnSelectIcon);

        btnAdd = findViewById(R.id.btnAddCategory);
        btnUpdate = findViewById(R.id.btnUpdateCategory);
        btnDelete = findViewById(R.id.btnDeleteCategory);
        btnSearch = findViewById(R.id.btnSearchCategory);


        btnSelectIcon.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, 100);
        });

        btnAdd.setOnClickListener(v -> {
            try {
                int id = Integer.parseInt(etId.getText().toString().trim());
                String name = etName.getText().toString().trim();
                String type = etType.getText().toString().trim();
                String icon = selectedImageUri != null ? selectedImageUri.toString() : "";

                if(name.isEmpty() || type.isEmpty()) {
                    Toast.makeText(this, "Name y Type son obligatorios", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean ok = db.addCategory(id, name, type, icon);
                Toast.makeText(this, ok ? "Agregado correctamente" : "ID ya existe", Toast.LENGTH_SHORT).show();
                if(ok) {
                    loadedCategoryId = id;
                }

            } catch (NumberFormatException e) {
                Toast.makeText(this, "ID inválido", Toast.LENGTH_SHORT).show();
            }
        });

        btnSearch.setOnClickListener(v -> {
            try {
                int id = Integer.parseInt(etId.getText().toString().trim());
                Category c = db.getCategoryById(id);
                if (c != null) {
                    loadedCategoryId = c.getId();
                    etName.setText(c.getName());
                    etType.setText(c.getType());

                    if (!c.getIcon().isEmpty()) {
                        selectedImageUri = Uri.parse(c.getIcon());
                        imgIcon.setImageURI(selectedImageUri);
                    } else {
                        imgIcon.setImageResource(R.drawable.ic_launcher_background);
                        selectedImageUri = null;
                    }

                    Toast.makeText(this, "Encontrado", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "No existe", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "ID inválido", Toast.LENGTH_SHORT).show();
            }
        });

        btnUpdate.setOnClickListener(v -> {
            try {
                int newId = Integer.parseInt(etId.getText().toString().trim());
                if (loadedCategoryId == null) {
                    Toast.makeText(this, "Primero busca la categoría a actualizar", Toast.LENGTH_SHORT).show();
                    return;
                }

                String name = etName.getText().toString().trim();
                String type = etType.getText().toString().trim();
                String icon = selectedImageUri != null ? selectedImageUri.toString() : "";

                boolean ok = db.updateCategoryWithNewId(loadedCategoryId, newId, name, type, icon);
                if (ok) {
                    Toast.makeText(this, "Actualizado correctamente", Toast.LENGTH_SHORT).show();
                    loadedCategoryId = newId;
                } else {
                    Toast.makeText(this, "No se pudo actualizar. ID ya existe.", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "ID inválido", Toast.LENGTH_SHORT).show();
            }
        });

        btnDelete.setOnClickListener(v -> {
            try {
                int id = Integer.parseInt(etId.getText().toString().trim());
                boolean ok = db.deleteCategory(id);
                Toast.makeText(this, ok ? "Eliminado" : "No existe", Toast.LENGTH_SHORT).show();
                if(ok) {
                    loadedCategoryId = null;
                    clearFields();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "ID inválido", Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == 100 && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();

            getContentResolver().takePersistableUriPermission(
                    selectedImageUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            );

            imgIcon.setImageURI(selectedImageUri);
        }
    }

    private void clearFields() {
        etId.setText("");
        etName.setText("");
        etType.setText("");
        imgIcon.setImageResource(R.drawable.ic_launcher_background);
        selectedImageUri = null;
    }
}
