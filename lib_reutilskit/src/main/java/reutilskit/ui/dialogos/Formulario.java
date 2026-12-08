package reutilskit.ui.dialogos;

import android.widget.CheckBox;
import android.widget.EditText;

import java.util.List;

public class Formulario {
    private final List<EditText> camposTexto;
    private final List<CheckBox> checkboxes;

    public Formulario(List<EditText> camposTexto, List<CheckBox> checkboxes) {
        this.camposTexto = camposTexto;
        this.checkboxes = checkboxes;
    }

    public String getTexto(int index) {
        if (index >= 0 && index < camposTexto.size()) {
            return camposTexto.get(index).getText().toString().trim();
        }
        return "";
    }

    public boolean isChecked(int index) {
        if (index >= 0 && index < checkboxes.size()) {
            return checkboxes.get(index).isChecked();
        }
        return false;
    }
}