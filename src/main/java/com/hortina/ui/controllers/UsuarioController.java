package com.hortina.ui.controllers;

import com.hortina.dao.UsuarioDAO;
import com.hortina.model.Usuario;
import com.hortina.util.CsvExporter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
import java.util.Optional;

public class UsuarioController {

    @FXML private TableView<Usuario> tableUsuarios;
    @FXML private TableColumn<Usuario, Long> colId;
    @FXML private TableColumn<Usuario, String> colNombre;
    @FXML private TableColumn<Usuario, String> colEmail;

    @FXML private Button btnAdd;
    @FXML private Button btnEdit;
    @FXML private Button btnDelete;
    @FXML private Button btnExport;

    private UsuarioDAO dao = new UsuarioDAO();
    private ObservableList<Usuario> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        loadData();

        btnAdd.setOnAction(e -> onAdd());
        btnEdit.setOnAction(e -> onEdit());
        btnDelete.setOnAction(e -> onDelete());
        btnExport.setOnAction(e -> onExport());
    }

    private void loadData() {
        List<Usuario> usuarios = dao.findAll();
        data.setAll(usuarios);
        tableUsuarios.setItems(data);
    }

    private void onAdd() {
        Usuario u = showUsuarioDialog(new Usuario());
        if (u != null) {
            if (dao.insert(u)) loadData();
        }
    }

    private void onEdit() {
        Usuario selected = tableUsuarios.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selecciona un usuario para editar.");
            return;
        }
        Usuario edited = showUsuarioDialog(selected);
        if (edited != null) {
            if (dao.update(edited)) loadData();
        }
    }

    private void onDelete() {
        Usuario selected = tableUsuarios.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selecciona un usuario para borrar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Borrar usuario seleccionado?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            if (dao.delete(selected.getId())) loadData();
        }
    }

    private void onExport() {
        FileChooser chooser = new FileChooser();
        chooser.setInitialFileName("usuarios.csv");
        File file = chooser.showSaveDialog(tableUsuarios.getScene().getWindow());
        if (file != null) {
            CsvExporter.exportUsuariosToCsv(dao.findAll(), file);
            showAlert("Exportado a CSV: " + file.getAbsolutePath());
        }
    }

    private Usuario showUsuarioDialog(Usuario usuario) {
        Dialog<Usuario> dialog = new Dialog<>();
        dialog.setTitle("Usuario");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField nombre = new TextField(usuario.getNombre());
        TextField email = new TextField(usuario.getEmail());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Nombre:"), nombre);
        grid.addRow(1, new Label("Email:"), email);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getScene().getWindow().setWidth(400);
        dialog.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                usuario.setNombre(nombre.getText());
                usuario.setEmail(email.getText());
                return usuario;
            }
            return null;
        });

        Optional<Usuario> res = dialog.showAndWait();
        return res.orElse(null);
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.showAndWait();
    }
}
