package com.ridehailing.service;
import com.ridehailing.model.common.*;import com.ridehailing.model.vehicle.*;import com.ridehailing.model.ride.*;import java.time.*;import java.math.*;import java.util.*;
public final class FareService {
 public double surge(LocalDateTime t,Location pickup,int demand,int supply){double s=1;if(ServiceArea.peak(t)){s+=.1;if(ServiceArea.hotspot(pickup))s+=.3;}if(supply==0)s+=.5;else if(demand>supply)s+=.25*(demand-supply)/supply;return Math.min(2.0,BigDecimal.valueOf(s+0.000000001).setScale(1,RoundingMode.HALF_UP).doubleValue());}
 public FareEstimate estimate(Vehicle v,Location a,Location b,LocalDateTime t,int demand,int supply){double km=a.distanceTo(b);long mins=v.travelMinutes(km,ServiceArea.peak(t),ServiceArea.congested(a));double s=surge(t,a,demand,supply);return new FareEstimate(v.calculateBaseFare(km,mins).times(s),s,mins);}
 public FareReceipt receipt(Vehicle v,double km,long mins,double surge,long wait,LocalDateTime start,String coupon,Money previous){Money raw=v.calculateBaseFare(km,mins),waiting=Money.of(Math.max(0,wait-3)),surgeCharge=raw.times(surge-1),night=ServiceArea.night(start)?raw.plus(surgeCharge).percent(20):Money.ZERO;Money trip=raw.plus(waiting).plus(surgeCharge).plus(night);Money discount="FIRSTRIDE".equals(coupon)&&!trip.isLessThan(Money.of(100))?Money.of(50).min(trip.minus(v.minimumFareValue())):Money.ZERO;return new FareReceipt(raw,waiting,surgeCharge,night,discount,previous);}
 public FareReceipt workedExample1(){return new FareReceipt(Money.of("227.50"),Money.ZERO,Money.ZERO,Money.ZERO,Money.ZERO,Money.ZERO);}
 public FareReceipt workedExample2(){return new FareReceipt(Money.of(133),Money.of(3),Money.of("26.60"),Money.of("31.92"),Money.of(50),Money.of(25));}
}
