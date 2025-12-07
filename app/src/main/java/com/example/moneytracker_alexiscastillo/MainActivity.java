package com.example.moneytracker_alexiscastillo;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText edtId, edtType, edtAmount, edtCategory, edtDescription, edtDate, edtPayment;

    DBHelper db;

    Integer loadedId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DBHelper(this);

        edtId = findViewById(R.id.edtId);
        edtType = findViewById(R.id.edtType);
        edtAmount = findViewById(R.id.edtAmount);
        edtCategory = findViewById(R.id.edtCategory);
        edtDescription = findViewById(R.id.edtDescription);
        edtDate = findViewById(R.id.edtDate);
        edtPayment = findViewById(R.id.edtPayment);
    }

    public void btnAddOnClick(View v) {
        String idStr = edtId.getText().toString().trim();
        Integer optionalId = null;

        if (!idStr.isEmpty()) {
            try { optionalId = Integer.parseInt(idStr); }
            catch (NumberFormatException e) {
                Toast.makeText(this,"ID inválido",Toast.LENGTH_SHORT).show();
                return;
            }
        }

        String type = edtType.getText().toString().trim();
        String amountStr = edtAmount.getText().toString().trim();

        if (type.isEmpty() || amountStr.isEmpty()) {
            Toast.makeText(this,"Tipo y monto obligatorios",Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try { amount = Double.parseDouble(amountStr); }
        catch (NumberFormatException e) {
            Toast.makeText(this,"Monto inválido",Toast.LENGTH_SHORT).show();
            return;
        }

        String category = edtCategory.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();
        String date = edtDate.getText().toString().trim();
        String payment = edtPayment.getText().toString().trim();

        long res = db.insertTransactionWithId(optionalId, type, amount, category, desc, date, payment);

        if (res == -1) {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        } else if (res == -2) {
            Toast.makeText(this, "El ID especificado ya existe", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Registro guardado correctamente", Toast.LENGTH_SHORT).show();
            edtId.setText(String.valueOf(res));
            loadedId = (int) res;
        }
    }

    public void btnUpdateOnClick(View v) {
        String idStr = edtId.getText().toString().trim();
        if (idStr.isEmpty()) {
            Toast.makeText(this,"Ingrese un ID",Toast.LENGTH_SHORT).show();
            return;
        }

        int newId;
        try { newId = Integer.parseInt(idStr); }
        catch (NumberFormatException e) {
            Toast.makeText(this,"ID inválido",Toast.LENGTH_SHORT).show();
            return;
        }

        if (loadedId == null) {
            Toast.makeText(this,"No hay registro cargado",Toast.LENGTH_LONG).show();
            return;
        }

        String type = edtType.getText().toString().trim();
        String amountStr = edtAmount.getText().toString().trim();

        if (type.isEmpty() || amountStr.isEmpty()) {
            Toast.makeText(this,"Tipo y monto obligatorios",Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try { amount = Double.parseDouble(amountStr); }
        catch (NumberFormatException e) {
            Toast.makeText(this,"Monto inválido",Toast.LENGTH_SHORT).show();
            return;
        }

        String category = edtCategory.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();
        String date = edtDate.getText().toString().trim();
        String payment = edtPayment.getText().toString().trim();

        boolean ok;

        if (loadedId != newId) {
            ok = db.updateTransactionWithNewId(loadedId, newId, type, amount, category, desc, date, payment);
        } else {
            ok = db.updateTransaction(loadedId, type, amount, category, desc, date, payment);
        }

        if (ok) {
            Toast.makeText(this, "Registro actualizado correctamente", Toast.LENGTH_SHORT).show();
            loadedId = newId;
            edtId.setText(String.valueOf(newId));
        } else {
            Toast.makeText(this, "Error al actualizar el registro", Toast.LENGTH_LONG).show();
        }
    }

    public void btnDeleteOnClick(View v) {
        String idStr = edtId.getText().toString().trim();
        if (idStr.isEmpty()) {
            Toast.makeText(this,"Ingrese ID para eliminar",Toast.LENGTH_SHORT).show();
            return;
        }

        int id;
        try { id = Integer.parseInt(idStr); }
        catch (NumberFormatException e) {
            Toast.makeText(this,"ID inválido",Toast.LENGTH_SHORT).show();
            return;
        }

        boolean ok = db.deleteTransaction(id);

        if (ok) {
            Toast.makeText(this,"Registro eliminado correctamente", Toast.LENGTH_SHORT).show();
            loadedId = null;
            limpiarCampos();
        } else {
            Toast.makeText(this,"ID no encontrado", Toast.LENGTH_SHORT).show();
        }
    }

    public void btnShowOnClick(View v) {
        String idStr = edtId.getText().toString().trim();
        if (idStr.isEmpty()) {
            Toast.makeText(this,"Ingrese un ID",Toast.LENGTH_SHORT).show();
            return;
        }

        int id;
        try { id = Integer.parseInt(idStr); }
        catch (NumberFormatException e) {
            Toast.makeText(this,"ID inválido",Toast.LENGTH_SHORT).show();
            return;
        }

        Transaction t = db.getTransactionById(id);

        if (t == null) {
            Toast.makeText(this, "No existe un registro con el ID " + id, Toast.LENGTH_SHORT).show();
        } else {
            edtId.setText(String.valueOf(t.getId()));
            edtType.setText(t.getType());
            edtAmount.setText(String.valueOf(t.getAmount()));
            edtCategory.setText(t.getCategory());
            edtDescription.setText(t.getDescription());
            edtDate.setText(t.getDate());
            edtPayment.setText(t.getPaymentMethod());
            loadedId = t.getId();

            Toast.makeText(this, "Datos cargados correctamente", Toast.LENGTH_SHORT).show();
        }
    }

    private void limpiarCampos() {
        edtId.setText("");
        edtType.setText("");
        edtAmount.setText("");
        edtCategory.setText("");
        edtDescription.setText("");
        edtDate.setText("");
        edtPayment.setText("");
    }
}
