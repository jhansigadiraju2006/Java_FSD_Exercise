package com.ridehailing.service;
import com.ridehailing.model.ride.*;import com.ridehailing.model.user.*;import com.ridehailing.model.common.*;import com.ridehailing.model.payment.*;import com.ridehailing.model.vehicle.*;import com.ridehailing.notification.*;import com.ridehailing.exception.*;import com.ridehailing.time.SimulatedClock;import java.util.*;import java.time.*;
public final class RideService {
 private final List<Ride> rides=new ArrayList<>(); private final FareService fares; private final MatchingService matching; private final SimulatedClock clock; private final Random random=new Random(2026); private final List<Notifier> notifiers;
 public RideService(FareService f,MatchingService m,SimulatedClock c,List<Notifier> n){fares=f;matching=m;clock=c;notifiers=n;}
 public Ride bookRide(Customer c,Location a,Location b,VehicleType t,int pax)throws RideHailingException{return bookRide(c,a,b,t,pax,PaymentMethod.CASH,null);}
 public Ride bookRide(Customer c,Location a,Location b,VehicleType t,int pax,PaymentMethod pm)throws RideHailingException{return bookRide(c,a,b,t,pax,pm,null);}
 public Ride bookRide(Customer c,Location a,Location b,VehicleType t,int pax,PaymentMethod pm,String coupon)throws RideHailingException{
  if(!ServiceArea.contains(a)||!ServiceArea.contains(b))throw new OutOfServiceAreaException("Pickup/drop outside Chennai Metro"); double km=a.distanceTo(b);
  if(km<.5||km>60||!t.canCarry(pax)||c.getLocation().distanceTo(a)>1)throw new InvalidBookingException("Invalid distance, passenger count or pickup location");
  if(coupon!=null&&(!coupon.equals("FIRSTRIDE")||c.hasUsedCoupon(coupon)))throw new InvalidBookingException("Unknown or already-used coupon");
  for(Ride old:rides)if(old.getRequest().customer().equals(c)){if(old.getStatus()==RideStatus.PAYMENT_PENDING)throw new PaymentPendingException("Pay pending ride before booking");if(old.getStatus().active())throw new ActiveRideExistsException("Customer already has an active ride");}
  int demand=(int)rides.stream().filter(r->r.getStatus().active()&&r.getRequest().pickup().isWithinKm(a,3)).count()+1; int supply=(int)matching.availableCount(t,a); double surge=fares.surge(clock.now(),a,demand,supply);
  Ride ride=new Ride(new RideRequest(c,a,b,t,pax,pm,coupon,clock.now()),surge,random); rides.add(ride); c.addRide(ride); return ride;
 }
 public void dispatch(Ride r)throws RideHailingException{Captain c=matching.dispatch(r,clock.now());c.acceptRide(r.getId(),clock.now());long mins=(long)Math.ceil(c.getLocation().distanceTo(r.getRequest().pickup())/25*60);clock.advanceMinutes(mins);c.reachPickup(r.getRequest().pickup());r.assignCaptain(c,clock.now(),clock.now());notifyAll(r.getRequest().customer(),RideEvent.CAPTAIN_ASSIGNED,"Captain "+c.getName()+" assigned");}
 public void arrive(Ride r)throws RideHailingException{r.markArrived(clock.now());}
 public void start(Ride r,String otp)throws RideHailingException{long mins=r.getCaptain().getVehicle().travelMinutes(r.getRequest().pickup().distanceTo(r.getRequest().drop()),ServiceArea.peak(clock.now()),ServiceArea.congested(r.getRequest().pickup()));r.start(otp,clock.now(),mins);notifyAll(r.getRequest().customer(),RideEvent.RIDE_STARTED,"Ride started");}
 public FareReceipt finishAndPay(Ride r,Payable payment)throws RideHailingException{long mins=r.getCaptain().getVehicle().travelMinutes(r.getCurrentLocation().distanceTo(r.getDestination()),ServiceArea.peak(clock.now()),ServiceArea.congested(r.getCurrentLocation()));clock.advanceMinutes(mins);r.reachDestination(clock.now());FareReceipt receipt=fares.receipt(r.getCaptain().getVehicle(),r.actualDistanceKm(),mins,r.getSurge(),0,clock.now(),r.getRequest().coupon(),r.getRequest().customer().getOutstandingFees());try{r.setPendingReceipt(receipt);payment.pay(receipt.getTotal());r.complete(receipt,clock.now());r.getCaptain().finishRide(r.getCurrentLocation(),clock.now());notifyAll(r.getRequest().customer(),RideEvent.RIDE_COMPLETED,"Ride completed: "+receipt.getTotal());}catch(RideHailingException e){r.markPaymentPending(clock.now());notifyAll(r.getRequest().customer(),RideEvent.PAYMENT_FAILED,e.getMessage());throw e;}return receipt;}
 public FareReceipt retryPayment(Ride r,Payable payment)throws RideHailingException{
  if(r.getStatus()!=RideStatus.PAYMENT_PENDING)throw new InvalidRideStatusException("Ride is not awaiting payment");
  FareReceipt receipt=r.getPendingReceipt();
  if(receipt==null)throw new InvalidRideStatusException("Pending ride has no receipt");
  payment.pay(receipt.getTotal());
  r.complete(receipt,clock.now());
  r.getCaptain().finishRide(r.getCurrentLocation(),clock.now());
  notifyAll(r.getRequest().customer(),RideEvent.RIDE_COMPLETED,"Payment retry completed: "+receipt.getTotal());
  return receipt;
 }
 public List<Ride> all(){return Collections.unmodifiableList(rides);} private void notifyAll(User u,RideEvent e,String m){for(Notifier n:notifiers)if(n.handles(e))n.notify(u,e,m);}
}
