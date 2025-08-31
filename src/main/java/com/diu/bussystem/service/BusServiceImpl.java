package com.diu.bussystem.service;

import com.diu.bussystem.model.Bus;
import com.diu.bussystem.repository.BusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class BusServiceImpl implements BusService {

    @Autowired
    private BusRepository busRepository;


    @Scheduled(cron = "0 0 0 * * ?")
    public void updateBusDates() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate dayAfterTomorrow = tomorrow.plusDays(1);


        Iterable<Bus> busesToday = busRepository.findByJourneyDate(today);
        for (Bus bus : busesToday) {
            if (bus.getJourneyDate().isEqual(today)) {
                bus.setJourneyDate(tomorrow);
                busRepository.save(bus);
            }
        }


        Iterable<Bus> busesTomorrow = busRepository.findByJourneyDate(tomorrow);
        for (Bus bus : busesTomorrow) {
            if (bus.getJourneyDate().isEqual(tomorrow)) {
                bus.setJourneyDate(dayAfterTomorrow);
                busRepository.save(bus);
            }
        }

        System.out.println("Bus dates updated to the next day for today's and tomorrow's buses.");
    }


    @Override
    public Bus getBusById(Long id) {
        return busRepository.findById(id).orElse(null);
    }
}
