package com.codarini.ojeda.medtrackfinal.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.codarini.ojeda.medtrackfinal.model.Usuario;

public class UserViewModel extends ViewModel {

    private final MutableLiveData<Usuario> usuario = new MutableLiveData<>();

    public LiveData<Usuario> getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario u) {
        usuario.setValue(u);
    }
}