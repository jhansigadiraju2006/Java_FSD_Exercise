package com.ridehailing.model.ride;import java.time.LocalDateTime;public record TimelineEntry(LocalDateTime time,RideStatus status,String note){}
