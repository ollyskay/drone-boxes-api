package com.acme.droneboxes.service;

import com.acme.droneboxes.dto.BoxDto;
import com.acme.droneboxes.dto.ItemDto;
import com.acme.droneboxes.dto.LoadItemsRequest;
import com.acme.droneboxes.exception.BoxNotFoundException;
import com.acme.droneboxes.exception.BusinessRuleException;
import com.acme.droneboxes.model.Box;
import com.acme.droneboxes.model.BoxState;
import com.acme.droneboxes.model.Item;
import com.acme.droneboxes.repository.BoxRepository;
import com.acme.droneboxes.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BoxService {

    private static final int MIN_BATTERY_FOR_LOADING = 25;

    private final BoxRepository boxRepository;
    private final ItemRepository itemRepository;


    @Transactional
    public BoxDto.Response createBox(BoxDto.CreateRequest request) {
        if (boxRepository.existsByTxref(request.getTxref())) {
            throw new BusinessRuleException("A box with txref '" + request.getTxref() + "' already exists");
        }
        Box box = Box.builder()
                .txref(request.getTxref())
                .weightLimit(request.getWeightLimit())
                .batteryCapacity(request.getBatteryCapacity())
                .state(BoxState.IDLE)
                .build();
        return toResponse(boxRepository.save(box));
    }


    @Transactional
    public List<ItemDto.Response> loadBox(Long boxId, LoadItemsRequest request) {
        Box box = findBoxById(boxId);

        if (box.getBatteryCapacity() < MIN_BATTERY_FOR_LOADING) {
            throw new BusinessRuleException(
                "Box battery (" + box.getBatteryCapacity() + "%) is below the minimum required " +
                MIN_BATTERY_FOR_LOADING + "% to load items"
            );
        }

        if (box.getState() != BoxState.IDLE && box.getState() != BoxState.LOADING) {
            throw new BusinessRuleException(
                "Box is currently in state '" + box.getState() + "' and cannot be loaded. " +
                "Only IDLE or LOADING boxes can receive items."
            );
        }

        double incomingWeight = request.getItems().stream()
                .mapToDouble(ItemDto.Request::getWeight)
                .sum();

        double currentLoad = itemRepository.findByBoxId(boxId).stream()
                .mapToDouble(Item::getWeight)
                .sum();

        if (currentLoad + incomingWeight > box.getWeightLimit()) {
            throw new BusinessRuleException(
                "Loading these items (" + incomingWeight + "gr) would exceed the box weight limit of " +
                box.getWeightLimit() + "gr. Current load: " + currentLoad + "gr."
            );
        }

        box.setState(BoxState.LOADING);
        boxRepository.save(box);

        List<Item> savedItems = request.getItems().stream()
                .map(dto -> {
                    Item item = Item.builder()
                            .name(dto.getName())
                            .weight(dto.getWeight())
                            .code(dto.getCode())
                            .box(box)
                            .build();
                    return itemRepository.save(item);
                })
                .collect(Collectors.toList());

        return savedItems.stream().map(this::toItemResponse).collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public List<ItemDto.Response> getLoadedItems(Long boxId) {
        findBoxById(boxId); // validate box exists
        return itemRepository.findByBoxId(boxId).stream()
                .map(this::toItemResponse)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public List<BoxDto.Response> getAvailableBoxes() {

        return boxRepository.findAll().stream()
                .filter(box -> (box.getState() == BoxState.IDLE || box.getState() == BoxState.LOADING)
                        && box.getBatteryCapacity() >= MIN_BATTERY_FOR_LOADING)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public int getBatteryLevel(Long boxId) {
        return findBoxById(boxId).getBatteryCapacity();
    }


    @Transactional(readOnly = true)
    public List<BoxDto.Response> getAllBoxes() {
        return boxRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }


    private Box findBoxById(Long id) {
        return boxRepository.findById(id)
                .orElseThrow(() -> new BoxNotFoundException("Box not found with id: " + id));
    }

    private BoxDto.Response toResponse(Box box) {
        double currentLoad = box.getItems() != null
                ? box.getItems().stream().mapToDouble(Item::getWeight).sum()
                : 0.0;
        return BoxDto.Response.builder()
                .id(box.getId())
                .txref(box.getTxref())
                .weightLimit(box.getWeightLimit())
                .batteryCapacity(box.getBatteryCapacity())
                .state(box.getState())
                .currentLoad(currentLoad)
                .build();
    }

    private ItemDto.Response toItemResponse(Item item) {
        return ItemDto.Response.builder()
                .id(item.getId())
                .name(item.getName())
                .weight(item.getWeight())
                .code(item.getCode())
                .build();
    }
}
