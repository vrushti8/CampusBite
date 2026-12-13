package com.example.campusbite.repositories;
public interface ApiCallback<T> { void onSuccess(T value); void onError(String message); }
