package ru.bouh.zombieplague2.fun.rockets.base;

/** 1.7.10 ru.BouH_.fun.rockets.base.IOwner: rockets that remember their owner name. */
public interface IOwner {
    String getOwner();

    void setOwner(String owner);

    boolean equals(String owner);
}
