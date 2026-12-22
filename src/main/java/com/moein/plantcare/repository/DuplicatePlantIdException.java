package com.moein.plantcare.repository;

public class DuplicatePlantIdException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public DuplicatePlantIdException(Throwable cause) {
		super(cause);
	}
}