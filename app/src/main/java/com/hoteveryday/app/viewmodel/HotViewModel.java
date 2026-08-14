package com.hoteveryday.app.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.hoteveryday.app.data.HotRepository;
import com.hoteveryday.app.model.HotPayload;
import com.hoteveryday.app.model.HotUiState;
import com.hoteveryday.app.model.Platform;

public final class HotViewModel extends ViewModel {
    private final HotRepository repository = new HotRepository();
    private final MutableLiveData<HotUiState> uiState = new MutableLiveData<>();
    private Platform selectedPlatform = Platform.WEIBO;

    public HotViewModel() {
        load(false);
    }

    public LiveData<HotUiState> getUiState() {
        return uiState;
    }

    public void selectPlatform(Platform platform) {
        if (platform == selectedPlatform) return;
        selectedPlatform = platform;
        load(false);
    }

    public void refresh() {
        load(true);
    }

    private void load(boolean forceRefresh) {
        Platform requestPlatform = selectedPlatform;
        uiState.setValue(HotUiState.loading(requestPlatform, repository.peek(requestPlatform)));
        repository.load(requestPlatform, forceRefresh, new HotRepository.Callback() {
            @Override
            public void onSuccess(HotPayload payload) {
                // 快速切换平台时，旧请求仍可进入缓存，但不能覆盖当前页面。
                if (requestPlatform != selectedPlatform) return;
                uiState.setValue(HotUiState.success(requestPlatform, payload));
            }

            @Override
            public void onError(String message) {
                if (requestPlatform != selectedPlatform) return;
                uiState.setValue(HotUiState.error(requestPlatform, message));
            }
        });
    }

    @Override
    protected void onCleared() {
        repository.close();
    }
}

