package com.example.campusbite;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.campusbite.models.CampusOrder;
import com.example.campusbite.models.CartEntry;
import com.example.campusbite.repositories.ApiCallback;
import com.example.campusbite.repositories.OrderRepository;

import java.util.ArrayList;
import java.util.List;

/** Holds checkout submission state across Activity recreation. */
public class CheckoutViewModel extends ViewModel {
    public enum Phase { IDLE, SUBMITTING, SUCCESS, ERROR }

    public static final class State {
        public final Phase phase;
        @Nullable public final CampusOrder order;
        @Nullable public final String error;

        private State(Phase phase, @Nullable CampusOrder order, @Nullable String error) {
            this.phase = phase; this.order = order; this.error = error;
        }
        static State idle() { return new State(Phase.IDLE, null, null); }
        static State submitting() { return new State(Phase.SUBMITTING, null, null); }
        static State success(CampusOrder order) { return new State(Phase.SUCCESS, order, null); }
        static State error(String message) { return new State(Phase.ERROR, null, message); }
    }

    private final MutableLiveData<State> state = new MutableLiveData<>(State.idle());
    private final OrderRepository repository = new OrderRepository();

    public LiveData<State> getState() { return state; }

    public void submit(String name, String studentId, String pickupTime, List<CartEntry> cart) {
        State current = state.getValue();
        if (current != null && current.phase == Phase.SUBMITTING) return;
        state.setValue(State.submitting());
        List<CartEntry> snapshot = new ArrayList<>(cart);
        repository.createOrder(name, studentId, pickupTime, snapshot, new ApiCallback<CampusOrder>() {
            @Override public void onSuccess(CampusOrder order) { state.postValue(State.success(order)); }
            @Override public void onError(String message) { state.postValue(State.error(message)); }
        });
    }

    public void consumeResult() { state.setValue(State.idle()); }
}
