package in.aurawear.lab;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.ZonedDateTime;

/** One local wall-clock sample for the verified 564 / 801 profile. */
final class WatchClock {
 static byte[] encode(ZonedDateTime now){
  int year=now.getYear();
  int seconds=now.getZone().getRules().getStandardOffset(now.toInstant()).getTotalSeconds();
  if(year<2000||year>2100||seconds%60!=0)throw new IllegalArgumentException();
  return ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN)
    .put((byte)3).put((byte)1).putShort((short)year)
    .put((byte)now.getMonthValue()).put((byte)now.getDayOfMonth())
    .put((byte)now.getHour()).put((byte)now.getMinute()).put((byte)now.getSecond())
    .put((byte)(now.getDayOfWeek().getValue()-1)).putInt(0).putShort((short)(seconds/60)).array();
 }
}
