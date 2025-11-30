package com.example.demo.exception;

public final class BankExceptions {
    private BankExceptions() {
    }

    public abstract static class BankException extends RuntimeException {
        private final String problemClass;

        protected BankException(String problemClass, String details) {
            super("[" + problemClass + "] " + details);
            this.problemClass = problemClass;
        }

        public String getProblemClass() {
            return problemClass;
        }
    }

    public static final class AccountNotFoundException extends BankException {
        public AccountNotFoundException(String details) {
            super("NotFoundAccount", details);
        }
    }

    public static final class AccountInactiveException extends BankException {
        public AccountInactiveException(String details) {
            super("AccountInactive", details);
        }
    }

    public static final class InsufficientFundsException extends BankException {
        public InsufficientFundsException(String details) {
            super("InsufficientFunds", details);
        }
    }
}

