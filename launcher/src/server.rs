use std::io::{Read, Write};
use std::net::{TcpStream, ToSocketAddrs};
use std::time::Duration;

fn number(mut n: u32, out: &mut Vec<u8>) {
    loop {
        let b = (n & 127) as u8;
        n >>= 7;
        out.push(if n > 0 { b | 128 } else { b });
        if n == 0 {
            return;
        }
    }
}

fn read(stream: &mut impl Read) -> Option<u32> {
    let mut value = 0;
    for i in 0..5 {
        let mut b = [0u8];
        stream.read_exact(&mut b).ok()?;
        value |= ((b[0] & 127) as u32) << (7 * i);
        if b[0] & 128 == 0 {
            return Some(value);
        }
    }
    None
}

pub fn players(host: &str, port: u16) -> Option<(u32, u32)> {
    let wait = Duration::from_secs(4);
    let address = (host, port).to_socket_addrs().ok()?.find(|a| a.is_ipv4())?;
    let mut stream = TcpStream::connect_timeout(&address, wait).ok()?;
    stream.set_read_timeout(Some(wait)).ok()?;
    let mut hello = vec![0];
    number(763, &mut hello);
    number(host.len() as u32, &mut hello);
    hello.extend(host.as_bytes());
    hello.extend(port.to_be_bytes());
    hello.push(1);
    let mut out = Vec::new();
    number(hello.len() as u32, &mut out);
    out.extend(hello);
    out.extend([1, 0]);
    stream.write_all(&out).ok()?;
    read(&mut stream)?;
    read(&mut stream)?;
    let size = read(&mut stream)?.min(1 << 20);
    let mut body = vec![0; size as usize];
    stream.read_exact(&mut body).ok()?;
    let reply: serde_json::Value = serde_json::from_slice(&body).ok()?;
    let count = |k: &str| reply["players"][k].as_u64().map(|v| v as u32);
    Some((count("online")?, count("max")?))
}
