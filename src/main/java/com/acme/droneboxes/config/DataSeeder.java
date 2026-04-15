package com.acme.droneboxes.config;

import com.acme.droneboxes.model.Box;
import com.acme.droneboxes.model.BoxState;
import com.acme.droneboxes.model.Item;
import com.acme.droneboxes.repository.BoxRepository;
import com.acme.droneboxes.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final BoxRepository boxRepository;
    private final ItemRepository itemRepository;

    @Override
    public void run(String... args) {
        log.info("Seeding initial data...");

        Box box1 = Box.builder()
                .txref("BOX_ALPHA_001")
                .weightLimit(500.0)
                .batteryCapacity(90)
                .state(BoxState.IDLE)
                .build();

        Box box2 = Box.builder()
                .txref("BOX_BETA_002")
                .weightLimit(300.0)
                .batteryCapacity(20) // Low battery — not available for loading
                .state(BoxState.IDLE)
                .build();

        Box box3 = Box.builder()
                .txref("BOX_GAMMA_003")
                .weightLimit(450.0)
                .batteryCapacity(75)
                .state(BoxState.LOADING)
                .build();

        Box box4 = Box.builder()
                .txref("BOX_DELTA_004")
                .weightLimit(500.0)
                .batteryCapacity(100)
                .state(BoxState.DELIVERING)
                .build();

        boxRepository.saveAll(List.of(box1, box2, box3, box4));

        Item item1 = Item.builder()
                .name("medicine_pack_A")
                .weight(120.0)
                .code("MED_A_001")
                .box(box3)
                .build();

        Item item2 = Item.builder()
                .name("supply-kit-B")
                .weight(80.0)
                .code("SUPPLY_B_002")
                .box(box3)
                .build();

        itemRepository.saveAll(List.of(item1, item2));

        log.info("Seeded {} boxes and {} items", boxRepository.count(), itemRepository.count());
    }
}
